# ComPDFKit SDK Tools

## Overview
The `ComPDFKit_Tools` module is an integrated part of the `ComPDFKit SDK`, offering a complete set of common PDF functionalities for quick PDF viewing and editing. If the interface provided by the `ComPDFKit_Tools` module does not meet your product requirements, you can also integrate the `ComPDFKit SDK` yourself to achieve the desired UI. Please note that the functionalities presented by this module do not represent all the capabilities of the `ComPDFKit SDK`. If you cannot find the feature you need, please contact our sales team.

<img src="screenshots/img_1.jpg" style="zoom: 15%;" />

## Add the ComPDFKit PDF SDK Package

In addition to the `ComPDFKit_Tools` module source code, we also provide a Gradle-based integration option. To ensure compatibility, please make sure the tools module version matches the `ComPDFKit SDK` version.

```diff
dependencies {
  implementation 'com.compdf:compdfkit:2.2.1'
  implementation 'com.compdf:compdfkit-ui:2.2.1'
+  implementation 'com.compdf:compdfkit-tools:2.2.1'
}
```

## Usage

For unified annotation/form action interception, legacy configuration migration,
and per-reader callbacks, see the sections below and `AnnotationActionConfigTest` / `AnnotationActionInstrumentedTest`.

The ComPDFKit_Tools module provides two main components: [CPDFDocumentActivity](./src/main/java/com/compdfkit/tools/common/pdf/CPDFDocumentActivity.java) and [CPDFDocumentFragment.java](./src/main/java/com/compdfkit/tools/common/pdf/CPDFDocumentFragment.java). These components enable you to easily implement PDF functionalities.

### CPDFDocumentActivity

Use CPDFDocumentActivity to display a PDF document:
```java
// Open with the built-in default configuration.
CPDFDocumentActivity.startActivity(context, uri, password);
CPDFDocumentActivity.startActivity(context, filePath, password);

// Or pass a configuration: the built-in default, a modified copy, or your own JSON file.
CPDFConfiguration configuration = CPDFConfigurationUtils.defaultConfig(context);
CPDFDocumentActivity.startActivity(context, uri, password, configuration);
CPDFDocumentActivity.startActivity(context, filePath, password, configuration);
```

### CPDFDocumentFragment

Use CPDFDocumentFragment to load a PDF document into a Fragment:
```java
// Open with the built-in default configuration.
CPDFDocumentFragment documentFragment = CPDFDocumentFragment.newInstance(filePath, password);
CPDFDocumentFragment documentFragment = CPDFDocumentFragment.newInstance(uri, password);

// Or pass a configuration.
CPDFConfiguration configuration = CPDFConfigurationUtils.defaultConfig(context);
CPDFDocumentFragment documentFragment = CPDFDocumentFragment.newInstance(
  filePath,
  password,
  configuration);

CPDFDocumentFragment documentFragment = CPDFDocumentFragment.newInstance(
  uri,
  password,
  configuration);
```

### Configuration Parsing and Applying

`CPDFConfigurationUtils.defaultConfig(context)` returns the configuration shipped inside
`ComPDFKit_Tools` (`assets/tools_default_configuration.json`), so callers no longer need to know
the file name. The name itself is available as
`CPDFConfigurationUtils.DEFAULT_CONFIGURATION_ASSET`.

- Every call parses the JSON again and returns an independent instance. A returned configuration
  can be modified freely without affecting another call's result.
- To customize only a few options, get the default configuration, change it, and pass it to
  `CPDFDocumentFragment.newInstance(...)` or `CPDFDocumentActivity.startActivity(...)`:

```java
CPDFConfiguration configuration = CPDFConfigurationUtils.defaultConfig(context);
configuration.readerViewConfig.themes = ReaderViewConfig.Themes.Dark;
CPDFDocumentFragment.newInstance(filePath, password, configuration);
```

- `normalConfig(context, fileName)` is unchanged and remains the entry point for any other JSON
  configuration asset.
- The overloads without a configuration parameter — `newInstance(filePath, password)`,
  `newInstance(uri, password)`, `startActivity(context, filePath, password)` and
  `startActivity(context, uri, password)` — use the built-in default configuration. The same
  fallback applies when the overloads that take a configuration receive `null`, or when a
  fragment's arguments contain no configuration. Passing `null` selects the default
  configuration; it does not disable configuration.

**Overriding the built-in file.** Gradle merges the assets of the application module and its
libraries into the APK, and a file from the application module wins over the same path in a
library (project dependency or AAR). Placing `tools_default_configuration.json` in the
application's `src/main/assets/` therefore replaces the file shipped in `ComPDFKit_Tools` for
`defaultConfig(context)` and every other reader of that asset. This was verified by building
`PDFViewer` with such a file and checking the packaged APK. Keep the JSON schema compatible with
the bundled format, because `ComPDFKit_Tools` parses the file with the same parser.

**Parsing and applying.** The public flow is unchanged: obtain a `CPDFConfiguration` with
`CPDFConfigurationUtils.defaultConfig(...)`, `CPDFConfigurationUtils.normalConfig(...)` or
`fromJson(...)` and pass it to
`CPDFDocumentFragment.newInstance(path, password, configuration)`. Internally the work is split so
each part can be read on its own:

- `com.compdfkit.tools.common.pdf.config.json` parses the JSON document.
  `CPDFConfigurationParser` is the only public class there; one package-private parser per section
  (`modeConfig`, `toolbarConfig`, annotations, content editor, forms, creation, reader view,
  `global`, context menus) fills its own part of the model. `CPDFConfigurationUtils.fromJson`
  delegates to it, so parsing results — including `null` for an invalid document — are unchanged.
- `com.compdfkit.tools.common.pdf.config.apply` applies a parsed configuration.
  `CPDFConfigApplier.applyOnCreateView(...)` decides toolbar visibility before the document opens,
  and `CPDFConfigApplier.applyOnDocumentReady(...)` applies reader view, annotation, content
  editor, form, mode and UI style settings once it is open. `CPDFDocumentFragment` calls both;
  a subclass that overrides `applyConfiguration()` must call through to it.
- The `apply*` methods of `CPDFApplyConfigUtil` are deprecated forwarders kept for compatibility.
  To read values of the configuration that is in effect, use `CPDFViewCtrl#getCPDFConfiguration()`
  or `CPDFInstanceContext#configOf(View)`.

### Multiple CPDFDocumentFragment instances

Several `CPDFDocumentFragment` (or `CPDFViewCtrl`) instances can be shown in one Activity. Each
one keeps its own configuration, theme and custom event receiver:

- The configuration passed to `newInstance` is copied, so one object can be shared between
  fragments without one fragment changing it for the other.
- Context menus, dialogs and themes read the configuration of the document they belong to.
- Route custom events (toolbar buttons, context menu items, style dialogs ...) of one fragment
  to its own receiver. Once set, that fragment's events no longer reach
  `CPDFCustomEventCallbackHelper`; passing `null` scopes them without a receiver.

```java
documentFragment.setInitListener(pdfView -> {
    documentFragment.setCustomEventCallback(extraMap -> {
        // Events of this fragment only
    });
});
```

- When two fragments are visible at the same time, decide which one handles the system back
  press, and how leaving the document is handled:

```java
leftFragment.setBackPressedHandlingEnabled(true);
rightFragment.setBackPressedHandlingEnabled(false);
// Called instead of forwarding the back press to the Activity after saving / discarding.
leftFragment.setOnExitRequestListener(() -> closeLeftPane());
```

Deprecated, kept for compatibility (they reflect the configuration or theme applied most
recently by any document view): `CPDFApplyConfigUtil#getConfiguration()`,
`CPDFApplyConfigUtil#getGlobalThemeId()`, the parameterless
`CPDFApplyConfigUtil#get*ContextMenuConfig()` methods and `CPDFSearchReplaceDatas`. Use
`CPDFViewCtrl#getCPDFConfiguration()`, `CPDFInstanceContext#configOf(View)` or the
`get*ContextMenuConfig(View)` overloads instead.

### Custom Annotation Appearance

Requires ComPDFKit SDK 3.2.1 or later. `CPDFDocumentFragment` and `CPDFViewCtrl` expose the
SDK annotation overlay renderer and action interceptor APIs, so you can draw your own content
on top of annotations and form fields and handle their taps without subclassing:

```java
CPDFDocumentFragment fragment = CPDFDocumentFragment.newInstance(path, password, configuration);

// Can be called right after newInstance(); registrations made before the view is
// created are applied before the document opens.
SignaturePlaceholderRenderer renderer = new SignaturePlaceholderRenderer();
fragment.addAnnotationOverlayRenderer(renderer);
fragment.addAnnotationActionInterceptor(event -> {
    if (event.getActionType() == CPDFAnnotationActionEvent.ActionType.FORM_FILL
            && event.getAnnotation() instanceof CPDFSignatureWidget) {
        startMySigningFlow(event);
        return true;   // consume the tap; the default action does not run
    }
    return false;      // let the next interceptor or the default action handle it
});

// After the business data shown by an overlay changes:
fragment.invalidateAnnotationOverlay(annotation);

// Remove the customization (overlays are redrawn automatically):
fragment.removeAnnotationOverlayRenderer(renderer);
```

| Method | Notes |
| --- | --- |
| `addAnnotationOverlayRenderer` / `removeAnnotationOverlayRenderer` | Renderers draw in registration order. Adding a registered renderer has no effect. Overlays redraw automatically. |
| `getAnnotationOverlayRenderers` | Unmodifiable list in drawing order. |
| `invalidateAnnotationOverlay` / `invalidateAnnotationOverlays` | Redraw after your own data changes. Ignored before the view is created. |
| `addAnnotationActionInterceptor` / `removeAnnotationActionInterceptor` | Called in registration order until one returns `true`. Adding a registered interceptor has no effect. |
| `getAnnotationActionInterceptors` | Unmodifiable list in call order. |

Behavior:

- Call all methods on the main thread; renderers and interceptors are also called on the main thread.
- Registrations belong to the reader view, not to the document. They stay active when another document is opened in the same fragment.
- Types listed in `annotationsConfig.interceptAnnotationActions` / `formsConfig.interceptFormWidgetActions`
  (or all types when the `interceptAll...` flags are set) are handled by the Tools configuration first and
  do not reach your interceptors. Leave those settings empty when you use interceptors.
- If you replace a Tools implementation with `getAnnotImplRegistry().registImpl(...)`, the Tools
  configuration interception no longer applies to that type; your interceptors still do.
- Overlays are display only: they are not written to the PDF and do not appear when saving, printing,
  flattening, sharing, or in thumbnails.
- If a renderer or interceptor references an Activity or other long-lived object, remove it in `onDestroy`.

For renderer coordinates, `CPDFAnnotationOverlayContext`, touchable overlays, action types and
`CPDFAnnotation.setCustomData`, see the ComPDFKit Android developer guide
"Custom annotation overlays and action interception".

### Ink Undo/Redo Behavior

While editing an Ink annotation, configure the source used by Undo and Redo through
`configuration.annotationsConfig.inkUndoRedoMode`. The default is `HYBRID`: it uses Ink
stroke history first, then falls back to document annotation history when Ink has no
available operation. In hybrid mode, Redo replays the exact sources previously undone,
so it never changes order merely because Ink history is available.

```java
// Default: Ink first, then document history.
configuration.annotationsConfig.inkUndoRedoMode = AnnotationsConfig.InkUndoRedoMode.HYBRID;

// Preserve the previous behavior: only undo or redo current Ink strokes.
configuration.annotationsConfig.inkUndoRedoMode = AnnotationsConfig.InkUndoRedoMode.INK_ONLY;

// Always operate on document annotation history, including while editing Ink.
configuration.annotationsConfig.inkUndoRedoMode = AnnotationsConfig.InkUndoRedoMode.DOCUMENT_ONLY;
```

The JSON equivalent in `annotationsConfig` is `"inkUndoRedoMode": "hybrid"`,
`"inkOnly"`, or `"documentOnly"`.

### Watermark

If you only need to use the watermark function, you can use `CWatermarkEditDialog` alone. The following is an example of use:

```java
// The example uses the sample document located in the assets directory
String path = CFileUtils.getAssetsTempFile(this, "test.pdf", "test.pdf");
CWatermarkEditDialog editDialog = CWatermarkEditDialog.newInstance();
// You can pass the file path or URI of the PDF document directly
editDialog.setDocument(path, null);
// Or pass an existing CPDFDocument object
// editDialog.setDocument(document);
editDialog.setPageIndex(0);
// Set the saving path of the document with watermark added. If not set, when you click [Save],
// a file directory selection pop-up window will pop up for saving.
File saveFile = new File(getFilesDir(), "temp/test.pdf");
editDialog.setSavePath(saveFile.getAbsolutePath());
editDialog.setDefaultText("ComPDFKit");
// editDialog.setDefaultImagePath("xxx.png");
editDialog.setCompleteListener(pdfFile -> {
  if (!TextUtils.isEmpty(pdfFile)){
    openPDF(pdfFile);
  }
  editDialog.dismiss();
});
editDialog.show(getSupportFragmentManager(), "addWatermarkDialog");

private void openPDF(String path){
  CPDFDocumentActivity.startActivity(this, path, "");
}
```

<img src="screenshots/img_2.jpg" style="zoom: 30%;" />

### Encryption

If you need to set an opening password or permission password for a document, you can do so through `CDocumentEncryptionDialog`. The following is an example:

```java
private void encryption(){
  String path = CFileUtils.getAssetsTempFile(this, "test_SetPassword.pdf", "test_SetPassword.pdf");

  CPDFDocument document = new CPDFDocument(this);
  document.open(path);

  CPDFDocument.PDFDocumentPermissions permission = document.getPermissions();
  //only has user permission
  if (permission == CPDFDocument.PDFDocumentPermissions.PDFDocumentPermissionsUser) {
    // You can enter the owner permissions password and reload the pdf to gain owner permissions
    CInputOwnerPwdDialog inputOwnerPwdDialog = CInputOwnerPwdDialog.newInstance();
    inputOwnerPwdDialog.setDocument(document);
    inputOwnerPwdDialog.setConfirmClickListener(ownerPassword -> {
      inputOwnerPwdDialog.dismiss();
      document.reload(ownerPassword);
      showEncryptionDialog(document);
    });
    inputOwnerPwdDialog.show(getSupportFragmentManager(), "inputOwnerPwdDialog");
    return;
  }
  showEncryptionDialog(document);
}

private void showEncryptionDialog(CPDFDocument document){
  CDocumentEncryptionDialog encryptionDialog = CDocumentEncryptionDialog.newInstance();
  encryptionDialog.setDocument(document);
  encryptionDialog.setEncryptionResultListener((isRemoveSecurity, result, filePath, password) -> openPDF(filePath));
  encryptionDialog.show(getSupportFragmentManager(), "showEncryptionDialog");
}

private void openPDF(String path){
  CPDFDocumentActivity.startActivity(this, path, "");
}
```

<img src="screenshots/img_3.jpg" style="zoom: 30%;" />

### Tap text selection

[CPDFTapTextSelectionController](./src/main/java/com/compdfkit/tools/common/pdf/CPDFTapTextSelectionController.java)
provides opt-in text selection for PDF page taps. The default `AUTO` mode tries
paragraph, line, then word selection and stops at the first drawable selection.
Use `PARAGRAPH`, `LINE`, or `WORD` for a single granularity. Paragraph detection
uses reading-layer layout within the current page and column.

Create the controller on the main thread after creating the reader view, call
`attach()`, and keep the instance until calling `detach()` in `onDestroyView()`.
The class Javadoc includes a complete lifecycle example. The controller now uses
`IReaderViewCallback.onPageTap(PointF)` from the matching SDK AAR. Eligible page
taps return `true`, even when selection finds no text, suppressing all legacy
`onTapMainDocArea()` callbacks for that tap so fullscreen/toolbars do not toggle.
Unsupported interaction modes return `false`; page gaps retain legacy behavior.
`CPDFViewCtrl` forwards `onPageTap` to its registered `CPDFIReaderViewCallback`
listeners, notifying all listeners with separate points and returning their combined
consumption result to the SDK. Other point callbacks still receive consumed taps.

`CPDFDocumentFragment` does not install this controller automatically. Applications
can opt in by attaching a controller and selecting `LINE`, `WORD`, `PARAGRAPH`, or
`AUTO`; the default remains `AUTO`. Use `LINE` to select only the tapped line without
paragraph or word fallback.


### Click Configuration Migration Notes

`interceptNoteAction` / `interceptLinkAction` are deprecated; use `interceptAllAnnotationActions` / `interceptAnnotationActions` instead.
When either new field is explicitly provided, the new configuration takes precedence (including `false` and empty lists); legacy fields are migrated only when neither new field is set.
After parsing the default configuration and before binding, legacy fields can still be set; unset new fields remain `null` and are converted to effective defaults upon binding.
If you modify the configuration after binding, call `setCPDFConfiguration` again; new integrations should use the new fields.
For automated tests, see `AnnotationActionConfigTest` and `AnnotationActionInstrumentedTest`.
