import 'package:material_ui/material_ui.dart';

import '../components.dart';
import '../theme.dart';
import 'printer_service.dart';

Future<String?> showPrinterPicker(
  BuildContext context, {
  required List<PrinterOption> printers,
  required PrinterOption? saved,
  required Future<String> Function(PrinterOption option) onConnect,
  required Future<String> Function() onTestPrint,
}) {
  return showAppSheet<String>(
    context,
    builder: (context) => _PrinterSheet(
      printers: printers,
      saved: saved,
      onConnect: onConnect,
      onTestPrint: onTestPrint,
    ),
  );
}

class _PrinterSheet extends StatefulWidget {
  const _PrinterSheet({
    required this.printers,
    required this.saved,
    required this.onConnect,
    required this.onTestPrint,
  });

  final List<PrinterOption> printers;
  final PrinterOption? saved;
  final Future<String> Function(PrinterOption option) onConnect;
  final Future<String> Function() onTestPrint;

  @override
  State<_PrinterSheet> createState() => _PrinterSheetState();
}

class _PrinterSheetState extends State<_PrinterSheet> {
  String? _connecting;
  bool _testing = false;

  bool get _busy => _connecting != null || _testing;

  Future<void> _connect(PrinterOption option) async {
    if (_busy) return;
    setState(() => _connecting = option.address);
    final message = await widget.onConnect(option);
    if (!mounted) return;
    Navigator.of(context).pop(message);
  }

  Future<void> _test() async {
    if (_busy) return;
    setState(() => _testing = true);
    final message = await widget.onTestPrint();
    if (!mounted) return;
    Navigator.of(context).pop(message);
  }

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: !_busy,
      child: Container(
        decoration: const BoxDecoration(
          color: AppColors.surface,
          borderRadius: BorderRadius.vertical(
            top: Radius.circular(AppRadius.sheet),
          ),
        ),
        padding: const EdgeInsets.all(20),
        child: SafeArea(
          top: false,
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const Text('Pilih printer', style: AppTypography.heading),
              const SizedBox(height: 12),
              if (widget.printers.isEmpty)
                const Text(
                  'Tidak ada printer Bluetooth. Pair printer dulu di pengaturan Bluetooth HP.',
                  style: AppTypography.mutedBody,
                )
              else
                for (final option in widget.printers)
                  AppRow(
                    label: option.name,
                    value: _connecting == option.address
                        ? 'Menyambungkan..'
                        : option.address,
                    onTap: _busy ? null : () => _connect(option),
                  ),
              if (widget.saved != null) ...[
                const SizedBox(height: 16),
                CtaButton(
                  label: 'TEST PRINT',
                  loading: _testing,
                  onPressed: _busy ? null : _test,
                ),
              ],
              const SizedBox(height: 12),
              Semantics(
                button: true,
                enabled: !_busy,
                label: 'Tutup',
                child: GestureDetector(
                  behavior: HitTestBehavior.opaque,
                  onTap: _busy
                      ? null
                      : () => Navigator.of(context).maybePop(),
                  child: ConstrainedBox(
                    constraints: const BoxConstraints(minHeight: 44),
                    child: Center(
                      child: Text(
                        'TUTUP',
                        style: AppTypography.strong.copyWith(
                          color: _busy
                              ? AppColors.text.withValues(alpha: 0.45)
                              : AppColors.text,
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
