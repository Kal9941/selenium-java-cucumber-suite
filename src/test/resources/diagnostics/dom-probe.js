/*
 * In-page DOM probe used by the failure trace (FailureTrace.java) and the Inspector.
 * Same logic as playwright-e2e-portfolio src/support/domProbe.ts (port of traceFalha.js from
 * cypress-enterprise-suite): why an element is hidden, what covers it and what clips it.
 * Runs through executeScript, so it must be self-contained: no imports, no outer scope.
 */
function probeElement(el, testIdAttribute) {
  var cut = function (text, max) { return text.length > max ? text.slice(0, max) + '…' : text; };
  var brief = function (node) {
    if (!node) return '';
    var testId = node.getAttribute(testIdAttribute);
    var classes = (node.getAttribute('class') || '').trim().split(/\s+/).filter(Boolean).join('.');
    return node.tagName.toLowerCase() + (testId ? '[' + testIdAttribute + '=' + testId + ']' : '') + (classes ? '.' + cut(classes, 80) : '');
  };

  var win = el.ownerDocument.defaultView;
  var css = win.getComputedStyle(el);
  var r = el.getBoundingClientRect();

  var hiddenReasons = [];
  if (r.width === 0 || r.height === 0) hiddenReasons.push('zero size (' + Math.round(r.width) + 'x' + Math.round(r.height) + ')');
  for (var node = el; node && node !== el.ownerDocument.documentElement; node = node.parentElement) {
    var c = win.getComputedStyle(node);
    var who = node === el ? 'self' : brief(node);
    if (c.display === 'none') hiddenReasons.push('display:none on ' + who);
    if (c.visibility === 'hidden' || c.visibility === 'collapse') hiddenReasons.push('visibility:' + c.visibility + ' on ' + who);
    if (c.opacity === '0') hiddenReasons.push('opacity:0 on ' + who);
    if (node.hasAttribute('hidden')) hiddenReasons.push('hidden attribute on ' + who);
    if (node.getAttribute('aria-hidden') === 'true') hiddenReasons.push('aria-hidden=true on ' + who);
    // Contradictory state: assistive tech is told the node is shown while it is not rendered.
    if (node.getAttribute('aria-hidden') === 'false' && c.display === 'none') {
      hiddenReasons.push('aria-hidden=false but display:none on ' + who + ' (state/render mismatch)');
    }
    if (node.hasAttribute('inert')) hiddenReasons.push('inert on ' + who);
  }
  var inViewport = r.bottom > 0 && r.right > 0 && r.top < win.innerHeight && r.left < win.innerWidth;
  if (r.width > 0 && r.height > 0 && !inViewport) hiddenReasons.push('outside the viewport (x=' + Math.round(r.x) + ', y=' + Math.round(r.y) + ')');

  var cx = Math.round(r.x + r.width / 2);
  var cy = Math.round(r.y + r.height / 2);
  var top = r.width > 0 && r.height > 0 ? el.ownerDocument.elementFromPoint(cx, cy) : null;
  var coveredBy = top && top !== el && !el.contains(top) ? brief(top) : null;

  var clippedBy = [];
  for (var p = el.parentElement; p && p !== el.ownerDocument.documentElement && clippedBy.length < 3; p = p.parentElement) {
    var pc = win.getComputedStyle(p);
    if (pc.overflowX === 'visible' && pc.overflowY === 'visible') continue;
    var pr = p.getBoundingClientRect();
    if (r.left < pr.left || r.right > pr.right || r.top < pr.top || r.bottom > pr.bottom) {
      clippedBy.push({ ancestor: brief(p), overflow: pc.overflowX + '/' + pc.overflowY });
    }
  }

  var attributes = {};
  for (var i = 0; i < el.attributes.length; i++) attributes[el.attributes[i].name] = cut(el.attributes[i].value, 200);

  return {
    tag: el.tagName.toLowerCase(),
    testId: el.getAttribute(testIdAttribute),
    role: el.getAttribute('role'),
    ariaLabel: el.getAttribute('aria-label'),
    ariaHidden: el.getAttribute('aria-hidden'),
    text: cut((el.textContent || '').trim(), 100),
    rect: { x: Math.round(r.x), y: Math.round(r.y), w: Math.round(r.width), h: Math.round(r.height) },
    inViewport: inViewport,
    display: css.display,
    visibility: css.visibility,
    opacity: css.opacity,
    pointerEvents: css.pointerEvents,
    position: css.position,
    transform: css.transform,
    disabled: el.disabled === true || el.getAttribute('aria-disabled') === 'true',
    isFocused: el.ownerDocument.activeElement === el,
    hiddenReasons: hiddenReasons,
    coveredBy: coveredBy,
    clippedBy: clippedBy,
    attributes: attributes,
    html: cut(el.outerHTML, 320)
  };
}
