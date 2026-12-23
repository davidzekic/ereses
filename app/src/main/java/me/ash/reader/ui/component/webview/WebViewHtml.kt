package me.ash.reader.ui.component.webview

object WebViewHtml {

    const val HTML: String = """
<!DOCTYPE html>
<html dir="auto">
<head>
    <meta name="viewport" content="initial-scale=1, minimum-scale=1, maximum-scale=1, user-scalable=no, width=device-width, viewport-fit=cover" />
    <meta content="text/html; charset=utf-8" http-equiv="content-type"/>
    <style type="text/css" id="ry-style">
        %s
    </style>
    <base href="%s" />
</head>
<body>
<main>
    <article>
        %s
    </article>
</main>
<script>
%s
</script>
<script>
(function () {
    // The body fades in once the font is in and a moment has passed, so whatever settles while the
    // page loads (font swap, bold characters, image sizes) happens out of sight.
    var MIN_DELAY = 800, MAX_DELAY = 2000;
    var shown = false, fontsReady = false, delayDone = false;
    function reveal() {
        if (shown) return;
        shown = true;
        document.documentElement.classList.add('ready');
    }
    function check() { if (fontsReady && delayDone) requestAnimationFrame(reveal); }
    setTimeout(function () { delayDone = true; check(); }, MIN_DELAY);
    setTimeout(reveal, MAX_DELAY);
    if (document.fonts && document.fonts.ready) {
        document.fonts.ready.then(function () { fontsReady = true; check(); });
    } else {
        fontsReady = true;
    }
})();
</script>
</body>
</html>
"""
}
