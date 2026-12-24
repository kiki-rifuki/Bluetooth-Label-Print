import 'dart:async';

import 'package:material_ui/material_ui.dart';

import 'components.dart';
import 'data/printer_settings.dart';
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

  @override
  void initState() {
    super.initState();
    _loadSavedPrinter();
  }

  @override
  void dispose() {
    _toastTimer?.cancel();
    super.dispose();
  }

  Future<void> _loadSavedPrinter() async {
    final saved = await PrinterService.loadPrinter();
    if (!mounted || saved == null) return;
    setState(() {
      _savedPrinter = saved;
      _settings = _settings.copyWith(
        printerName: saved.name,
        printerAddress: saved.address,
      );
    });
  }

  void _go(AppPage page) {
    if (_page == page) return;
    setState(() => _page = page);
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

  Future<void> _openPrinterPicker() async {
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
                            child: _page == AppPage.home
                                ? _HomeView(
                                    connected: _connected,
                                    onConnect: _openPrinterPicker,
                                  )
                                : _SettingsView(page: _page),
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
  const _HomeView({required this.connected, required this.onConnect});

  final bool connected;
  final VoidCallback onConnect;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(20),
      child: Column(
        children: [
          if (!connected)
            Padding(
              padding: const EdgeInsets.only(bottom: 16),
              child: _PrinterBanner(onConnect: onConnect),
            ),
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
          const CtaButton(label: 'TAMBAH PDF'),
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
  const _SettingsView({required this.page});

  final AppPage page;

  String get _title => switch (page) {
        AppPage.label => 'Label',
        AppPage.cut => 'Potong',
        AppPage.bitmap => 'Bitmap',
        AppPage.home => 'Label',
      };

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(20),
      child: Column(
        children: [
          Expanded(
            child: BoxCard(
              child: Center(
                child: Text(_title, style: AppTypography.heading),
              ),
            ),
          ),
          const SizedBox(height: 16),
          const CtaButton(label: 'APPLY'),
        ],
      ),
    );
  }
}
