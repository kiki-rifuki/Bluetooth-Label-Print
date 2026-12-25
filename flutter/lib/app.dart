import 'dart:async';
import 'dart:typed_data';

import 'package:material_ui/material_ui.dart';

import 'components.dart';
import 'data/pdf_file.dart';
import 'data/printer_settings.dart';
import 'pdf/pdf_service.dart';
import 'printer/printer_service.dart';
import 'printer/printer_sheet.dart';
import 'printer/test_print.dart';
import 'theme.dart';

const tabCurve = Cubic(0.2, 0.8, 0.2, 1);

enum AppPage { home, label, cut, bitmap }

class LabelprintApp extends StatelessWidget {
  const LabelprintApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Labelprint',
      debugShowCheckedModeBanner: false,
      theme: buildAppTheme(),
      home: const AppShell(),
    );
  }
}

class AppShell extends StatefulWidget {
  const AppShell({super.key, this.initialPage = AppPage.home});

  final AppPage initialPage;

  @override
  State<AppShell> createState() => _AppShellState();
}

class _AppShellState extends State<AppShell> {
  late AppPage _page = widget.initialPage;
  PrinterSettings _settings = const PrinterSettings();
  PrinterOption? _savedPrinter;
  bool _connected = false;
  String? _toastMessage;
  bool _toastVisible = false;
  Timer? _toastTimer;

  final List<PdfFileItem> _files = [];
  int _nextFileId = 0;
  bool _picking = false;
  bool _printing = false;
  int _labelTotal = 0;
  bool _counting = false;
  Timer? _countTimer;
  int _countGeneration = 0;

  Uint8List? _previewBytes;
  bool _previewLoading = false;
  bool _showOriginal = false;
  Timer? _previewTimer;
  int _previewGeneration = 0;

  @override
  void initState() {
    super.initState();
    _loadInitialState();
  }

  @override
  void dispose() {
    _toastTimer?.cancel();
    _countTimer?.cancel();
    _previewTimer?.cancel();
    super.dispose();
  }

  Future<void> _loadInitialState() async {
    final stored = await PdfService.loadSettings();
    final saved = await PrinterService.loadPrinter();
    if (!mounted) return;
    var settings = stored ?? const PrinterSettings();
    if (saved != null) {
      settings = settings.copyWith(
        printerName: saved.name,
        printerAddress: saved.address,
      );
    }
    final address = settings.printerAddress.trim();
    setState(() {
      _settings = settings.validated();
      if (address.isNotEmpty) {
        _savedPrinter = saved ??
            PrinterOption(name: settings.printerName, address: address);
        _connected = true;
      }
    });
  }

  void _go(AppPage page) {
    if (_page == page) return;
    final wasOriginal = _showOriginal && _page == AppPage.bitmap;
    final nowOriginal = _showOriginal && page == AppPage.bitmap;
    setState(() => _page = page);
    if (_files.isNotEmpty && wasOriginal != nowOriginal) {
      _schedulePreview(immediate: true);
    }
  }

  void _showToast(String message) {
    _toastTimer?.cancel();
    setState(() {
      _toastMessage = message;
      _toastVisible = true;
    });
    _toastTimer = Timer(const Duration(milliseconds: 2200), () {
      if (!mounted) return;
      setState(() => _toastVisible = false);
      _toastTimer = Timer(const Duration(milliseconds: 200), () {
        if (!mounted) return;
        setState(() => _toastMessage = null);
      });
    });
  }

  void _schedulePreview({bool immediate = false}) {
    _previewTimer?.cancel();
    final first = _files.isEmpty ? null : _files.first;
    if (first == null) {
      _previewGeneration++;
      setState(() {
        _previewBytes = null;
        _previewLoading = false;
      });
      return;
    }
    final generation = ++_previewGeneration;
    final original = _showOriginal && _page == AppPage.bitmap;
    final settings = _settings;
    setState(() => _previewLoading = true);
    _previewTimer = Timer(Duration(milliseconds: immediate ? 0 : 350), () async {
      final bytes = await PdfService.renderPreview(
        uri: first.uri,
        settings: settings,
        original: original,
      );
      if (!mounted || generation != _previewGeneration) return;
      setState(() {
        _previewBytes = bytes;
        _previewLoading = false;
      });
    });
  }

  void _scheduleCount() {
    _countTimer?.cancel();
    final generation = ++_countGeneration;
    if (_files.isEmpty) {
      setState(() {
        _labelTotal = 0;
        _counting = false;
      });
      return;
    }
    final files = List<PdfFileItem>.from(_files);
    final settings = _settings;
    final fallback = labelCount(files, settings);
    setState(() {
      _labelTotal = fallback;
      _counting = settings.skipEmpty;
    });
    if (!settings.skipEmpty) return;
    _countTimer = Timer(const Duration(milliseconds: 200), () async {
      var total = fallback;
      try {
        total = await PdfService.countLabels(files: files, settings: settings);
      } catch (_) {
        total = fallback;
      }
      if (!mounted || generation != _countGeneration) return;
      setState(() {
        _labelTotal = total;
        _counting = false;
      });
    });
  }

  Future<void> _pickPdfs() async {
    if (_picking || _printing) return;
    setState(() => _picking = true);
    try {
      final result = await PdfService.pickPdfs();
      if (!mounted) return;
      if (result.files.isNotEmpty) {
        setState(() {
          for (final picked in result.files) {
            _files.add(
              PdfFileItem(
                id: _nextFileId++,
                uri: picked.uri,
                name: picked.name,
                pageCount: picked.pageCount,
              ),
            );
          }
        });
        _schedulePreview();
        _scheduleCount();
      }
      if (result.failed > 0) _showToast('Ada PDF yang tidak bisa dibuka.');
    } catch (error) {
      if (mounted) _showToast(pdfErrorMessage(error, 'Gagal membuka PDF'));
    } finally {
      if (mounted) setState(() => _picking = false);
    }
  }

  void _removeFile(int id) {
    if (_printing) return;
    setState(() => _files.removeWhere((file) => file.id == id));
    _schedulePreview();
    _scheduleCount();
    _showToast('File dihapus');
  }

  void _clearFiles() {
    if (_printing) return;
    setState(_files.clear);
    _schedulePreview();
    _scheduleCount();
    _showToast('Semua file dihapus');
  }

  void _updateCopies(int id, int copies) {
    if (_printing) return;
    final index = _files.indexWhere((file) => file.id == id);
    if (index < 0) return;
    final value = copies.clamp(1, PrinterSettings.maxCopies).toInt();
    if (_files[index].copies == value) return;
    setState(() => _files[index] = _files[index].copyWith(copies: value));
    _scheduleCount();
  }

  void _updateSettings(PrinterSettings settings) {
    final valid = settings.validated();
    setState(() => _settings = valid);
    _schedulePreview();
    _scheduleCount();
  }

  void _setOriginal(bool value) {
    if (_showOriginal == value) return;
    setState(() => _showOriginal = value);
    _schedulePreview(immediate: true);
  }

  Future<void> _applySettings() async {
    final valid = _settings.validated();
    try {
      await PdfService.saveSettings(valid);
    } catch (error) {
      if (mounted) {
        _showToast(pdfErrorMessage(error, 'Gagal menyimpan setelan'));
      }
      return;
    }
    if (!mounted) return;
    _go(AppPage.home);
    _showToast('Setelan diterapkan');
  }

  Future<void> _print() async {
    if (_printing || _picking || _files.isEmpty) return;
    if (_settings.printerAddress.trim().isEmpty) {
      _showToast('Cetak gagal: printer belum tersambung');
      return;
    }
    final files = List<PdfFileItem>.from(_files);
    final settings = _settings;
    setState(() => _printing = true);
    try {
      final sent = await PdfService.printBatch(
        files: files,
        settings: settings,
      );
      if (mounted) _showToast('Selesai. $sent label terkirim.');
    } catch (error) {
      if (mounted) {
        _showToast('Cetak gagal: ${pdfErrorMessage(error, 'Gagal mencetak')}');
      }
    } finally {
      if (mounted) setState(() => _printing = false);
    }
  }

  Future<void> _openPrinterPicker() async {
    if (_printing) return;
    final granted = await PrinterService.requestPermission();
    if (!mounted) return;
    if (!granted) {
      _showToast('Bluetooth tidak aktif atau izin Bluetooth ditolak.');
      return;
    }
    List<PrinterOption> printers;
    try {
      printers = await PrinterService.pairedPrinters();
    } catch (error) {
      if (!mounted) return;
      _showToast('Gagal membaca printer: ${printerErrorMessage(error)}');
      return;
    }
    if (!mounted) return;
    final message = await showPrinterPicker(
      context,
      printers: printers,
      saved: _savedPrinter,
      onConnect: _connectPrinter,
      onTestPrint: _testPrint,
    );
    if (!mounted) return;
    if (message != null) _showToast(message);
  }

  Future<String> _connectPrinter(PrinterOption option) async {
    try {
      await PrinterService.connect(option.address);
      await PrinterService.savePrinter(option);
      if (mounted) {
        setState(() {
          _savedPrinter = option;
          _connected = true;
          _settings = _settings.copyWith(
            printerName: option.name,
            printerAddress: option.address,
          );
        });
      }
      return 'Printer tersambung';
    } catch (error) {
      return 'Gagal menyambungkan: ${printerErrorMessage(error)}';
    }
  }

  Future<String> _testPrint() async {
    final address = _settings.printerAddress;
    if (address.isEmpty) return 'Pilih printer dulu';
    try {
      await PrinterService.send(address, testPrintJob(_settings));
      if (mounted) setState(() => _connected = true);
      return 'Test print terkirim';
    } catch (error) {
      if (mounted) setState(() => _connected = false);
      return 'Test print gagal: ${printerErrorMessage(error)}';
    }
  }

  @override
  Widget build(BuildContext context) {
    final home = _page == AppPage.home;
    final duration = motionDuration(context, 220);
    return Scaffold(
      backgroundColor: AppColors.bg,
      body: Stack(
        children: [
          SafeArea(
            child: Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 420),
                child: Column(
                  children: [
                    _Header(
                      home: home,
                      onBack: () => _go(AppPage.home),
                      onPrinter: _openPrinterPicker,
                    ),
                    if (!home)
                      _TabBar(
                        index: _page.index - 1,
                        onSelect: (index) => _go(AppPage.values[index + 1]),
                      ),
                    Expanded(
                      child: ClipRect(
                        child: AnimatedSwitcher(
                          duration: duration,
                          switchInCurve: Curves.easeOut,
                          switchOutCurve: Curves.easeOut,
                          transitionBuilder: (child, animation) {
                            final width = MediaQuery.sizeOf(context).width;
                            final offset = width <= 0 ? 0.0 : 16 / width;
                            return FadeTransition(
                              opacity: animation,
                              child: SlideTransition(
                                position: Tween<Offset>(
                                  begin: Offset(offset, 0),
                                  end: Offset.zero,
                                ).animate(animation),
                                child: child,
                              ),
                            );
                          },
                          child: KeyedSubtree(
                            key: ValueKey(_page),
                            child: home
                                ? _HomeView(
                                    connected: _connected,
                                    files: _files,
                                    labelTotal: _labelTotal,
                                    counting: _counting,
                                    printing: _printing,
                                    picking: _picking,
                                    onConnect: _openPrinterPicker,
                                    onAddPdf: _pickPdfs,
                                    onDeleteFile: _removeFile,
                                    onCopies: _updateCopies,
                                    onClear: _clearFiles,
                                    onPrint: _print,
                                  )
                                : _SettingsView(
                                    page: _page,
                                    settings: _settings,
                                    hasFiles: _files.isNotEmpty,
                                    previewBytes: _previewBytes,
                                    previewLoading: _previewLoading,
                                    showOriginal: _showOriginal,
                                    onShowOriginal: _setOriginal,
                                    onSettingsChanged: _updateSettings,
                                    onApply: _applySettings,
                                  ),
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
          if (_toastMessage != null)
            Positioned(
              left: 0,
              right: 0,
              bottom: MediaQuery.paddingOf(context).bottom + 90,
              child: Center(
                child: ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 420),
                  child: Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 20),
                    child: ToastBubble(
                      message: _toastMessage!,
                      visible: _toastVisible,
                    ),
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }
}

class _Header extends StatelessWidget {
  const _Header({
    required this.home,
    required this.onBack,
    required this.onPrinter,
  });

  final bool home;
  final VoidCallback onBack;
  final VoidCallback onPrinter;

  @override
  Widget build(BuildContext context) {
    return Container(
      color: AppColors.surface,
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 14),
      child: Row(
        children: [
          home
              ? const RoundButton(
                  semanticLabel: 'About',
                  child: Text('i'),
                )
              : RoundButton(
                  semanticLabel: 'Kembali',
                  onTap: onBack,
                  child: const Text('←'),
                ),
          const Expanded(
            child: Text(
              'LABELPRINT',
              textAlign: TextAlign.center,
              style: AppTypography.logo,
            ),
          ),
          RoundButton(
            semanticLabel: 'Bluetooth',
            onTap: onPrinter,
            child: const Text('BT'),
          ),
        ],
      ),
    );
  }
}

class _TabBar extends StatelessWidget {
  const _TabBar({required this.index, required this.onSelect});

  final int index;
  final ValueChanged<int> onSelect;

  static const labels = ['Label', 'Potong', 'Bitmap'];

  @override
  Widget build(BuildContext context) {
    final duration = motionDuration(context, 250);
    return Container(
      decoration: const BoxDecoration(
        border: Border(bottom: BorderSide(color: AppColors.line)),
      ),
      child: Stack(
        children: [
          Row(
            children: [
              for (var i = 0; i < labels.length; i++)
                Expanded(
                  child: Semantics(
                    button: true,
                    selected: i == index,
                    label: labels[i],
                    child: GestureDetector(
                      behavior: HitTestBehavior.opaque,
                      onTap: () => onSelect(i),
                      child: ConstrainedBox(
                        constraints: const BoxConstraints(minHeight: 44),
                        child: Center(
                          child: ExcludeSemantics(
                            child: Text(labels[i], style: AppTypography.strong),
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
            ],
          ),
          Positioned(
            left: 0,
            right: 0,
            bottom: 0,
            height: 3,
            child: IgnorePointer(
              child: AnimatedAlign(
                duration: duration,
                curve: tabCurve,
                alignment: Alignment(-1 + index.toDouble(), 0),
                child: FractionallySizedBox(
                  widthFactor: 1 / labels.length,
                  heightFactor: 1,
                  child: Container(color: AppColors.lime),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _HomeView extends StatelessWidget {
  const _HomeView({
    required this.connected,
    required this.files,
    required this.labelTotal,
    required this.counting,
    required this.printing,
    required this.picking,
    required this.onConnect,
    required this.onAddPdf,
    required this.onDeleteFile,
    required this.onCopies,
    required this.onClear,
    required this.onPrint,
  });

  final bool connected;
  final List<PdfFileItem> files;
  final int labelTotal;
  final bool counting;
  final bool printing;
  final bool picking;
  final VoidCallback onConnect;
  final VoidCallback onAddPdf;
  final ValueChanged<int> onDeleteFile;
  final void Function(int id, int copies) onCopies;
  final VoidCallback onClear;
  final VoidCallback onPrint;

  @override
  Widget build(BuildContext context) {
    final busy = printing || picking;
    return Padding(
      padding: const EdgeInsets.all(20),
      child: Column(
        children: [
          if (!connected)
            Padding(
              padding: const EdgeInsets.only(bottom: 16),
              child: _PrinterBanner(onConnect: onConnect),
            ),
          if (files.isEmpty) ...[
            const Expanded(
              child: Center(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      'Belum ada label',
                      textAlign: TextAlign.center,
                      style: AppTypography.heading,
                    ),
                    SizedBox(height: 8),
                    Text(
                      'Tambah PDF buat mulai.',
                      textAlign: TextAlign.center,
                      style: AppTypography.mutedBody,
                    ),
                  ],
                ),
              ),
            ),
            CtaButton(
              label: 'TAMBAH PDF',
              loading: picking,
              onPressed: busy ? null : onAddPdf,
            ),
          ] else ...[
            Expanded(
              child: ListView(
                padding: EdgeInsets.zero,
                children: [
                  const Text('Label lu', style: AppTypography.heading),
                  const SizedBox(height: 16),
                  for (final file in files)
                    Padding(
                      padding: const EdgeInsets.only(bottom: 12),
                      child: _FileCard(
                        file: file,
                        enabled: !busy,
                        onCopies: (copies) => onCopies(file.id, copies),
                        onDelete: () => onDeleteFile(file.id),
                      ),
                    ),
                  AppRow(
                    label: 'TAMBAH PDF',
                    trailing: const Text('+', style: AppTypography.strong),
                    onTap: busy ? null : onAddPdf,
                  ),
                ],
              ),
            ),
            const SizedBox(height: 12),
            Row(
              children: [
                const Text('Total Label', style: AppTypography.mutedBody),
                const SizedBox(width: 12),
                Expanded(
                  child: Text(
                    counting ? 'Menghitung label…' : '$labelTotal label',
                    textAlign: TextAlign.right,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: AppTypography.strong,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 12),
            CtaButton(
              label: 'PRINT',
              loading: printing,
              onPressed: picking ? null : onPrint,
            ),
            const SizedBox(height: 8),
            AppRow(
              label: 'HAPUS SEMUA',
              onTap: busy ? null : onClear,
            ),
          ],
        ],
      ),
    );
  }
}

class _FileCard extends StatelessWidget {
  const _FileCard({
    required this.file,
    required this.enabled,
    required this.onCopies,
    required this.onDelete,
  });

  final PdfFileItem file;
  final bool enabled;
  final ValueChanged<int> onCopies;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    return BoxCard(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      file.name,
                      style: AppTypography.strong,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                    ),
                    const SizedBox(height: 4),
                    Text(
                      '${file.pageCount} halaman',
                      style: AppTypography.mutedBody,
                    ),
                  ],
                ),
              ),
              RoundButton(
                semanticLabel: 'Hapus file',
                onTap: enabled ? onDelete : null,
                child: const Text('×'),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              const Expanded(
                child: Text('Salinan', style: AppTypography.mutedBody),
              ),
              RoundButton(
                semanticLabel: 'Kurangi salinan',
                onTap: enabled && file.copies > 1
                    ? () => onCopies(file.copies - 1)
                    : null,
                child: const Text('−'),
              ),
              SizedBox(
                width: 40,
                child: Text(
                  '${file.copies}',
                  textAlign: TextAlign.center,
                  style: AppTypography.strong,
                ),
              ),
              RoundButton(
                semanticLabel: 'Tambah salinan',
                onTap: enabled && file.copies < PrinterSettings.maxCopies
                    ? () => onCopies(file.copies + 1)
                    : null,
                child: const Text('+'),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _PrinterBanner extends StatelessWidget {
  const _PrinterBanner({required this.onConnect});

  final VoidCallback onConnect;

  @override
  Widget build(BuildContext context) {
    return BoxCard(
      color: AppColors.lime,
      padding: const EdgeInsets.fromLTRB(16, 12, 12, 12),
      child: Row(
        children: [
          Expanded(
            child: Text(
              'Printer belum tersambung',
              style: AppTypography.strong.copyWith(color: AppColors.bg),
            ),
          ),
          Semantics(
            button: true,
            label: 'Connect',
            child: GestureDetector(
              behavior: HitTestBehavior.opaque,
              onTap: onConnect,
              child: Container(
                constraints: const BoxConstraints(minHeight: 44),
                padding: const EdgeInsets.symmetric(horizontal: 14),
                alignment: Alignment.center,
                decoration: BoxDecoration(
                  color: AppColors.bg,
                  borderRadius: BorderRadius.circular(AppRadius.box),
                ),
                child: const Text('CONNECT', style: AppTypography.strong),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _SettingsView extends StatelessWidget {
  const _SettingsView({
    required this.page,
    required this.settings,
    required this.hasFiles,
    required this.previewBytes,
    required this.previewLoading,
    required this.showOriginal,
    required this.onShowOriginal,
    required this.onSettingsChanged,
    required this.onApply,
  });

  final AppPage page;
  final PrinterSettings settings;
  final bool hasFiles;
  final Uint8List? previewBytes;
  final bool previewLoading;
  final bool showOriginal;
  final ValueChanged<bool> onShowOriginal;
  final ValueChanged<PrinterSettings> onSettingsChanged;
  final VoidCallback onApply;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Expanded(
          child: SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(20, 20, 20, 0),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                SizedBox(
                  height: 260,
                  child: _PreviewCard(
                    hasFiles: hasFiles,
                    loading: previewLoading,
                    bytes: previewBytes,
                  ),
                ),
                if (page == AppPage.bitmap) ...[
                  const SizedBox(height: 16),
                  _BitmapSettings(
                    settings: settings,
                    showOriginal: showOriginal,
                    onShowOriginal: onShowOriginal,
                    onSettingsChanged: onSettingsChanged,
                  ),
                ],
              ],
            ),
          ),
        ),
        Padding(
          padding: const EdgeInsets.all(20),
          child: CtaButton(label: 'APPLY', onPressed: onApply),
        ),
      ],
    );
  }
}

class _PreviewCard extends StatelessWidget {
  const _PreviewCard({
    required this.hasFiles,
    required this.loading,
    required this.bytes,
  });

  final bool hasFiles;
  final bool loading;
  final Uint8List? bytes;

  @override
  Widget build(BuildContext context) {
    return BoxCard(
      padding: const EdgeInsets.all(12),
      child: !hasFiles
          ? const Center(
              child: Text('Preview PDF', style: AppTypography.mutedBody),
            )
          : Container(
              width: double.infinity,
              alignment: Alignment.center,
              padding: const EdgeInsets.all(8),
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(AppRadius.box),
              ),
              child: loading
                  ? const SizedBox(
                      width: 24,
                      height: 24,
                      child: CircularProgressIndicator(
                        strokeWidth: 3,
                        color: AppColors.bg,
                      ),
                    )
                  : bytes == null
                      ? Text(
                          'Preview tidak tersedia',
                          style: AppTypography.body.copyWith(color: AppColors.bg),
                        )
                      : Semantics(
                          image: true,
                          label: 'Preview label',
                          child: SizedBox.expand(
                            child: Image.memory(
                              bytes!,
                              fit: BoxFit.contain,
                              gaplessPlayback: true,
                            ),
                          ),
                        ),
            ),
    );
  }
}

class _BitmapSettings extends StatelessWidget {
  const _BitmapSettings({
    required this.settings,
    required this.showOriginal,
    required this.onShowOriginal,
    required this.onSettingsChanged,
  });

  final PrinterSettings settings;
  final bool showOriginal;
  final ValueChanged<bool> onShowOriginal;
  final ValueChanged<PrinterSettings> onSettingsChanged;

  @override
  Widget build(BuildContext context) {
    final dither = settings.bitmapMode == BitmapMode.dither;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        AppRow(
          label: 'Tampilan',
          value: showOriginal ? 'Asli' : 'Hasil',
          onTap: () => onShowOriginal(!showOriginal),
        ),
        AppRow(
          label: 'Mode',
          value: dither ? 'Dither' : 'Threshold',
          onTap: () => onSettingsChanged(
            settings.copyWith(
              bitmapMode: dither ? BitmapMode.threshold : BitmapMode.dither,
            ),
          ),
        ),
        AppRow(
          label: 'Invert',
          value: settings.invert ? 'On' : 'Off',
          onTap: () => onSettingsChanged(
            settings.copyWith(invert: !settings.invert),
          ),
        ),
        if (!dither) ...[
          AppRow(label: 'Threshold', value: '${settings.threshold}'),
          _ThresholdBar(
            value: settings.threshold,
            onChanged: (value) => onSettingsChanged(
              settings.copyWith(threshold: value),
            ),
          ),
          const SizedBox(height: 8),
        ],
      ],
    );
  }
}

class _ThresholdBar extends StatelessWidget {
  const _ThresholdBar({required this.value, required this.onChanged});

  final int value;
  final ValueChanged<int> onChanged;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      label: 'Nilai threshold',
      value: '$value',
      child: SizedBox(
        height: 44,
        child: LayoutBuilder(
          builder: (context, constraints) {
            final usable = constraints.maxWidth - 16;
            final fraction = value / 255;
            final x = 8 + usable * fraction;
            void update(double dx) {
              if (usable <= 0) return;
              final next = ((dx - 8) / usable).clamp(0.0, 1.0);
              onChanged((next * 255).round());
            }

            return GestureDetector(
              behavior: HitTestBehavior.opaque,
              onTapDown: (details) => update(details.localPosition.dx),
              onHorizontalDragStart: (details) =>
                  update(details.localPosition.dx),
              onHorizontalDragUpdate: (details) =>
                  update(details.localPosition.dx),
              child: Stack(
                children: [
                  Positioned(
                    left: 8,
                    right: 8,
                    top: 20,
                    child: Container(
                      height: 4,
                      decoration: BoxDecoration(
                        color: AppColors.line,
                        borderRadius: BorderRadius.circular(2),
                      ),
                    ),
                  ),
                  Positioned(
                    left: 8,
                    top: 20,
                    child: Container(
                      width: usable * fraction,
                      height: 4,
                      decoration: BoxDecoration(
                        color: AppColors.lime,
                        borderRadius: BorderRadius.circular(2),
                      ),
                    ),
                  ),
                  Positioned(
                    left: x - 8,
                    top: 8,
                    child: Container(
                      width: 16,
                      height: 28,
                      decoration: BoxDecoration(
                        color: AppColors.lime,
                        borderRadius: BorderRadius.circular(4),
                      ),
                    ),
                  ),
                ],
              ),
            );
          },
        ),
      ),
    );
  }
}
