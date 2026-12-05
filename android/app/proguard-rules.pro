# Métodos chamados pela página (window.DeckBridge.*)
-keepclassmembers class br.com.mayaraandrade.streamdeck.DeckBridge {
    @android.webkit.JavascriptInterface <methods>;
}
