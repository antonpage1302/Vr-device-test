# ARSHony OS app registry

The launcher reads `apps.json` asynchronously during startup. The built-in launcher list is not duplicated in `index.html`.

## Add an app

Add an object to the JSON array in `apps.json`:

```json
{
  "id": "my-web-app",
  "title": "My Web App",
  "icon": "assistant",
  "category": "productivity",
  "description": "Short app description.",
  "enabled": true,
  "optional": false,
  "entryPoint": {
    "type": "url",
    "url": "https://example.com/"
  },
  "window": {
    "width": 2.2,
    "height": 1.8,
    "style": "glass",
    "draggable": true
  }
}
```

- `id` is unique. For an existing native ARSHony scene, use `entryPoint.type: "internal"` and set `scene` to its existing scene ID.
- For a standalone web app, use `entryPoint.type: "url"` and provide an HTTPS URL. It opens in a draggable glass iframe window with minimize and close controls. Some websites block iframe embedding; use a page you control for reliable results.
- Set `optional: true` to keep an app in the Store until it is installed.
- `icon` accepts an existing Canvas glyph name, an emoji (or `emoji:📝`), or a relative/absolute image path (`.svg`, `.png`, `.webp`, `.jpg`). Unknown glyph names use the generic icon.
- For native windows, dimensions are expressed in spatial scene units. For URL windows, the same width/height values are converted to a compact pixel size.

The launcher displays at most 6 columns by 5 rows. Additional rows scroll vertically by pointer/touch drag, wheel, or a pinch-and-drag gesture. Internal app scenes use the shared glass window frame and window controls.
