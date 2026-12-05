package br.com.mayaraandrade.streamdeck;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** Ponte entre a página (index.html) e o Android. Na página fica em window.DeckBridge. */
public class DeckBridge {
    private final Activity activity;
    private final WebView web;
    private final ExecutorService background = Executors.newCachedThreadPool();
    private final AtomicBoolean scanning = new AtomicBoolean(false);

    DeckBridge(Activity activity, WebView web) {
        this.activity = activity;
        this.web = web;
    }

    void shutdown() {
        background.shutdownNow();
    }

    private void callJs(String js) {
        web.post(() -> web.evaluateJavascript(js, null));
    }

    // ------------------------------------------------------------ versão e links

    @JavascriptInterface
    public int versionCode() {
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28 ? (int) info.getLongVersionCode() : info.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    @JavascriptInterface
    public void openUrl(String url) {
        if (url == null || !(url.startsWith("https://") || url.startsWith("http://"))) return;
        activity.runOnUiThread(() -> {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) {
            }
        });
    }

    /** Lê o arquivo de versão no portfólio e entrega para window.onUpdateInfo. */
    @JavascriptInterface
    public void checkUpdate(String url) {
        if (url == null || !url.startsWith("https://")) return;
        background.submit(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setUseCaches(false);
                if (conn.getResponseCode() != 200) return;
                StringBuilder body = new StringBuilder();
                try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = in.readLine()) != null && body.length() < 20000) body.append(line).append('\n');
                }
                callJs("window.onUpdateInfo&&window.onUpdateInfo(" + JSONObject.quote(body.toString()) + ")");
            } catch (Exception ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    // ------------------------------------------------------------ QR code de conexão

    /** Abre o leitor de QR code do Google e entrega o texto para window.onQrScan(texto, erro). */
    @JavascriptInterface
    public void scanQr() {
        activity.runOnUiThread(() -> {
            GmsBarcodeScannerOptions options = new GmsBarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .build();
            GmsBarcodeScanning.getClient(activity, options)
                    .startScan()
                    .addOnSuccessListener(code -> {
                        String raw = code.getRawValue();
                        callJs("window.onQrScan&&window.onQrScan(" + JSONObject.quote(raw == null ? "" : raw) + ")");
                    })
                    .addOnCanceledListener(() -> callJs("window.onQrScan&&window.onQrScan(null,'cancel')"))
                    .addOnFailureListener(e -> callJs("window.onQrScan&&window.onQrScan(null,"
                            + JSONObject.quote("o leitor de QR code do Google Play não está disponível neste celular (" + e.getMessage() + ")") + ")"));
        });
    }

    // ------------------------------------------------------------ achar o PC na rede

    /** Procura na rede Wi‑Fi (/24) os aparelhos com alguma das portas abertas. Resposta em window.onPcScan. */
    @JavascriptInterface
    public void scan(String portsCsv) {
        if (!scanning.compareAndSet(false, true)) return;
        background.submit(() -> {
            try {
                runScan(portsCsv);
            } finally {
                scanning.set(false);
            }
        });
    }

    private void runScan(String portsCsv) {
        String localIp = findLocalAddress();
        if (localIp == null) {
            callJs("window.onPcScan&&window.onPcScan(null)");
            return;
        }
        List<Integer> ports = new ArrayList<>();
        for (String p : (portsCsv == null ? "" : portsCsv).split(",")) {
            try {
                ports.add(Integer.parseInt(p.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        if (ports.isEmpty()) ports.add(4455);

        String prefix = localIp.substring(0, localIp.lastIndexOf('.') + 1);
        List<String> found = Collections.synchronizedList(new ArrayList<>());
        int total = 254 * ports.size();
        AtomicInteger done = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(48);
        for (int i = 1; i <= 254; i++) {
            String ip = prefix + i;
            if (ip.equals(localIp)) {
                done.addAndGet(ports.size());
                continue;
            }
            for (int port : ports) {
                pool.submit(() -> {
                    try (Socket s = new Socket()) {
                        s.connect(new InetSocketAddress(ip, port), 450);
                        found.add("{\"ip\":\"" + ip + "\",\"port\":" + port + "}");
                    } catch (Exception ignored) {
                    }
                    int n = done.incrementAndGet();
                    if (n % 32 == 0) callJs("window.onPcScanProgress&&window.onPcScanProgress(" + n + "," + total + ")");
                });
            }
        }
        pool.shutdown();
        try {
            pool.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            return;
        }
        callJs("window.onPcScan&&window.onPcScan([" + String.join(",", found) + "])");
    }

    /** IP do celular na rede local (prefere o Wi‑Fi). */
    private static String findLocalAddress() {
        String fallback = null;
        try {
            for (NetworkInterface nif : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nif.isUp() || nif.isLoopback()) continue;
                for (InetAddress addr : Collections.list(nif.getInetAddresses())) {
                    if (!(addr instanceof Inet4Address) || !addr.isSiteLocalAddress()) continue;
                    if (nif.getName().startsWith("wlan")) return addr.getHostAddress();
                    if (fallback == null) fallback = addr.getHostAddress();
                }
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }
}
