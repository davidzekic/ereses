package me.ash.reader.ui.component.webview

object WebViewScript {

    fun get(boldCharacters: Boolean) = """
const BR_WORD_STEM_PERCENTAGE = 0.7;
const MAX_FIXATION_PARTS = 4;
const FIXATION_LOWER_BOUND = 0
function highlightText(sentenceText) {
	return sentenceText.replace(/\p{L}+/gu, (word) => {
		const { length } = word;

		const brWordStemWidth = length > 3 ? Math.round(length * BR_WORD_STEM_PERCENTAGE) : length;

		const firstHalf = word.slice(0, brWordStemWidth);
		const secondHalf = word.slice(brWordStemWidth);
		var htmlWord = "<br-bold>";
        htmlWord += makeFixations(firstHalf);
        htmlWord += "</br-bold>";
        if (secondHalf.length) {
            htmlWord += "<br-edge>";
            htmlWord += makeFixations(secondHalf);
            htmlWord += "</br-edge>";
        }
		return htmlWord;
	});
}

function makeFixations(textContent) {
	const COMPUTED_MAX_FIXATION_PARTS = textContent.length >= MAX_FIXATION_PARTS ? MAX_FIXATION_PARTS : textContent.length;

	const fixationWidth = Math.ceil(textContent.length * (1 / COMPUTED_MAX_FIXATION_PARTS));

	if (fixationWidth === FIXATION_LOWER_BOUND) {
		return '<br-fixation fixation-strength="1">' + textContent + '</br-fixation>';
	}

	const fixationsSplits = new Array(COMPUTED_MAX_FIXATION_PARTS).fill(null).map((item, index) => {
		const wordStartBoundary = index * fixationWidth;
		const wordEndBoundary = wordStartBoundary + fixationWidth > textContent.length ? textContent.length : wordStartBoundary + fixationWidth;

		return `<br-fixation fixation-strength="` + (index + 1) + `">` + textContent.slice(wordStartBoundary, wordEndBoundary) + `</br-fixation>`;
	});

	return fixationsSplits.join('');
}

const IGNORE_NODE_TAGS = ['STYLE', 'SCRIPT', 'BR-SPAN', 'BR-FIXATION', 'BR-BOLD', 'BR-EDGE', 'SVG', 'INPUT', 'TEXTAREA'];
function parseNode(node) {
    if (!node?.parentElement?.tagName || IGNORE_NODE_TAGS.includes(node.parentElement.tagName)) {
        return;
    }
    
    if (node.nodeType === Node.TEXT_NODE && node.nodeValue.length) {
        try {
            const brSpan = document.createElement('br-span');
            brSpan.innerHTML = highlightText(node.nodeValue);
            if (brSpan.childElementCount === 0) return;
            node.parentElement.replaceChild(brSpan, node); // JiffyReader keeps the old element around, but we don't need it
        } catch (e) {
            console.error('Error parsing text node:', e);
        }
        return;
    }
    
    if (node.hasChildNodes()) [...node.childNodes].forEach(parseNode);
}

function setBold(enabled) {
    if (enabled) {
        document.body.setAttribute("br-mode", "on");
        [...document.body.childNodes].forEach(parseNode);
    } else {
        document.body.setAttribute("br-mode", "off");
    }
}

${if (boldCharacters) "setBold(true);" else ""}

// A tap on the text itself: links, pictures and controls keep theirs.
document.addEventListener("click", function(event) {
    if (event.target.closest("a, img, button, input, video, audio, iframe, summary, label")) return;
    window.JavaScriptInterface.onPageTap();
});

// Lowercase and without diacritics, one character for one, so positions stay the same.
function ryFold(text) {
    var folded = "";
    for (var i = 0; i < text.length; i++) {
        var c = text[i];
        var plain = c === "\u0111" || c === "\u0110" ? "d" : c.normalize("NFD")[0];
        folded += plain.toLowerCase()[0];
    }
    return folded;
}

// Marks every occurrence of the query and says how many there are and where the current one is.
// A word may be split over several elements, so the text is searched as one string.
function ryFind(query, current, background, color) {
    document.querySelectorAll("mark.ry-find").forEach(function(mark) {
        var parent = mark.parentNode;
        mark.replaceWith(document.createTextNode(mark.textContent));
        parent.normalize();
    });
    var needle = ryFold(query.trim());
    if (needle.length < 2) return [0, 0, []];
    var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
    var nodes = [], text = "", node;
    while ((node = walker.nextNode())) {
        if (node.parentElement.closest("script, style")) continue;
        nodes.push({ node: node, start: text.length });
        text += node.nodeValue;
    }
    var folded = ryFold(text), hits = [];
    for (var at = folded.indexOf(needle); at >= 0; at = folded.indexOf(needle, at + needle.length)) {
        hits.push(at);
    }
    var shown = hits.length ? ((current % hits.length) + hits.length) % hits.length : 0;
    // From the end, so that splitting a node leaves the positions before it as they were.
    var top = 0;
    for (var h = hits.length - 1; h >= 0; h--) {
        var from = hits[h], to = from + needle.length;
        for (var n = nodes.length - 1; n >= 0; n--) {
            var start = nodes[n].start, piece = nodes[n].node;
            var a = Math.max(from - start, 0), b = Math.min(to - start, piece.nodeValue.length);
            if (a >= b) continue;
            var range = document.createRange();
            range.setStart(piece, a);
            range.setEnd(piece, b);
            var mark = document.createElement("mark");
            mark.className = "ry-find";
            mark.style.background = background;
            mark.style.color = color;
            // The other matches are fainter than the one stepped to.
            if (h !== shown) mark.style.opacity = "0.55";
            range.surroundContents(mark);
            if (h === shown) top = mark.getBoundingClientRect().top + window.scrollY;
        }
    }
    // The text around each of the first hits, as the book's search shows them.
    var snippets = hits.slice(0, 200).map(function(at) {
        var from = Math.max(at - 40, 0), to = Math.min(at + needle.length + 60, text.length);
        return (from > 0 ? "…" : "") + text.substring(from, to).replace(/\s+/g, " ").trim() + (to < text.length ? "…" : "");
    });
    return [hits.length, top, snippets];
}

var images = document.querySelectorAll("img");

images.forEach(function(img) {
    img.onload = function() {
        img.classList.add("loaded");
        console.log("Image width:", img.width, "px");
        if (img.width < 412) {
            img.classList.add("thin");
        }
    };

    img.onerror = function() {
        console.error("Failed to load image:", img.src);
    };
});
"""
}
