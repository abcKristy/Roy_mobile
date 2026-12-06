# Roy launcher icon

Source: [Roy mark in Figma](https://www.figma.com/design/Nos0kSnfZXW9lcAZJ3oEaR?node-id=49-388).
`launcher-mark.svg` is the original exported artwork. Background: `#F4EDE3`.

Regenerate platform PNGs with Python, PyMuPDF and Pillow installed:

```sh
python tools/app-icon/generate_icons.py
```

Android uses a beige adaptive background and a 108 dp foreground with the
original mark centered in 72 dp. The visible artwork stays inside the adaptive
icon safe region. Both launcher resource names keep their existing manifest
bindings. Raster fallbacks cover mdpi through xxxhdpi.

iOS uses the existing AppIcon catalog entry with an opaque 1024×1024 RGB image.
The operating system applies the outer icon mask; transparent SVG corners are
composited onto the same beige background when producing opaque square icons.
