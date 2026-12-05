// Run through Penpot execute_code. This installs a read-only update check.
// Capture before editing; compare after the update and layout have settled.
storage.designUpdateGuard = (() => {
  const files = new Set([
    "19c47d73-0a5d-8067-8008-bce3fe0ff2bc",
    "19c47d73-0a5d-8067-8008-bb97039e8895",
  ]);
  const shapeKeys = [
    "name", "type", "parentIndex", "x", "y", "width", "height",
    "hidden", "blocked", "opacity", "rotation", "clipContent",
    "constraintsHorizontal", "constraintsVertical", "fixedWhenScrolling",
    "borderRadius", "borderRadiusTopLeft", "borderRadiusTopRight",
    "borderRadiusBottomLeft", "borderRadiusBottomRight", "fills", "strokes",
  ];
  const textKeys = [
    "characters", "growType", "fontId", "fontFamily", "fontSize",
    "fontWeight", "fontStyle", "lineHeight", "letterSpacing", "align",
    "verticalAlign", "textTransform", "textDecoration",
  ];
  const flexKeys = [
    "dir", "wrap", "rowGap", "columnGap", "topPadding", "rightPadding",
    "bottomPadding", "leftPadding", "alignItems", "alignContent",
    "justifyContent", "horizontalSizing", "verticalSizing",
  ];
  function clean(value) {
    if (typeof value === "number") return Math.round(value * 10000) / 10000;
    if (Array.isArray(value)) return value.map(clean);
    if (value && typeof value === "object") {
      return Object.fromEntries(Object.keys(value).sort().map(k => [k, clean(value[k])]));
    }
    return value === undefined ? null : value;
  }
  function pick(object, keys) {
    return Object.fromEntries(keys.map(k => [k, clean(object[k])]));
  }
  function capture() {
    const file = penpot.currentFile;
    if (!files.has(file.id)) throw new Error("Unexpected Penpot file: " + file.id);
    const shapes = {};
    function visit(shape, page) {
      const component = shape.component();
      const item = {
        ...pick(shape, shapeKeys), page, parent: shape.parent?.id || null,
        children: (shape.children || []).map(s => s.id),
        component: component ? { id: component.id, library: component.libraryId } : null,
      };
      if (shape.type === "text") Object.assign(item, pick(shape, textKeys));
      if (shape.flex) item.flex = pick(shape.flex, flexKeys);
      shapes[shape.id] = item;
      for (const child of shape.children || []) visit(child, page);
    }
    for (const page of file.pages) {
      for (const shape of page.root.children) visit(shape, page.id);
    }
    return { file: file.id, pages: file.pages.map(p => ({ id: p.id, name: p.name })), shapes };
  }
  // Expected values must be listed by exact layer ID and property.
  // Layer creation/deletion uses { $layer: fullSnapshotOrNull }.
  function compare(before, after, expected = {}) {
    if (!before || !after || before.file !== after.file) {
      throw new Error("Missing checkpoint or mismatched Penpot files");
    }
    const unexpected = [];
    const changed = [];
    const equal = (a, b) => JSON.stringify(clean(a)) === JSON.stringify(clean(b));
    if (!equal(before.pages, after.pages)) unexpected.push({ id: "$pages", property: "pages" });
    for (const id of new Set([...Object.keys(before.shapes), ...Object.keys(after.shapes)])) {
      const a = before.shapes[id], b = after.shapes[id];
      if (!a || !b) {
        const diff = { id, property: "$layer", before: a || null, after: b || null };
        changed.push(diff);
        if (!Object.hasOwn(expected[id] || {}, "$layer") || !equal(expected[id].$layer, diff.after)) unexpected.push(diff);
        continue;
      }
      for (const property of new Set([...Object.keys(a), ...Object.keys(b)])) {
        if (equal(a[property], b[property])) continue;
        const diff = { id, property, before: a[property], after: b[property] };
        changed.push(diff);
        if (!Object.hasOwn(expected[id] || {}, property) || !equal(expected[id][property], b[property])) unexpected.push(diff);
      }
    }
    const unmet = [];
    for (const [id, values] of Object.entries(expected)) {
      for (const [property, value] of Object.entries(values)) {
        const actual = property === "$layer" ? after.shapes[id] || null : after.shapes[id]?.[property];
        if (!equal(value, actual)) unmet.push({ id, property, expected: value, actual });
      }
    }
    return { ok: unexpected.length === 0 && unmet.length === 0, changed, unexpected, unmet };
  }
  return { capture, compare };
})();
return { installed: true, file: penpot.currentFile.id };
