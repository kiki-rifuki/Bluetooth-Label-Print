import 'package:material_ui/material_ui.dart';

import 'theme.dart';

const ctaPressCurve = Curves.easeOut;

class CtaButton extends StatefulWidget {
  const CtaButton({
    super.key,
    required this.label,
    this.onPressed,
    this.loading = false,
  });

  final String label;
  final VoidCallback? onPressed;
  final bool loading;

  @override
  State<CtaButton> createState() => _CtaButtonState();
}

class _CtaButtonState extends State<CtaButton> {
  bool _pressed = false;

  bool get _enabled => widget.onPressed != null && !widget.loading;

  void _setPressed(bool value) {
    if (_pressed == value) return;
    setState(() => _pressed = value);
  }

  @override
  Widget build(BuildContext context) {
    final pressed = _pressed && _enabled;
    final disabled = widget.onPressed == null && !widget.loading;
    final duration = motionDuration(context, 80);
    return Semantics(
      button: true,
      enabled: _enabled,
      label: widget.label,
      child: GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTapDown: _enabled ? (_) => _setPressed(true) : null,
        onTapUp: _enabled ? (_) => _setPressed(false) : null,
        onTapCancel: _enabled ? () => _setPressed(false) : null,
        onTap: _enabled
            ? () {
                _setPressed(false);
                widget.onPressed?.call();
              }
            : null,
        child: ExcludeSemantics(
          child: AnimatedContainer(
            duration: duration,
            curve: ctaPressCurve,
            width: double.infinity,
            height: 56,
            transform: Matrix4.translationValues(
              pressed ? 3 : 0,
              pressed ? 4 : 0,
              0,
            ),
            decoration: BoxDecoration(
              color: disabled
                  ? AppColors.lime.withValues(alpha: 0.45)
                  : AppColors.lime,
              borderRadius: BorderRadius.circular(AppRadius.box),
              boxShadow: [
                BoxShadow(
                  color: pressed ? Colors.transparent : AppColors.text,
                  offset: pressed ? Offset.zero : const Offset(3, 4),
                ),
              ],
            ),
            alignment: Alignment.center,
            child: widget.loading
                ? const SizedBox(
                    width: 18,
                    height: 18,
                    child: CircularProgressIndicator(
                      strokeWidth: 3,
                      color: AppColors.bg,
                    ),
                  )
                : Text(
                    widget.label,
                    style: AppTypography.strong.copyWith(color: AppColors.bg),
                  ),
          ),
        ),
      ),
    );
  }
}

class RoundButton extends StatelessWidget {
  const RoundButton({
    super.key,
    required this.child,
    this.onTap,
    this.semanticLabel,
  });

  final Widget child;
  final VoidCallback? onTap;
  final String? semanticLabel;

  @override
  Widget build(BuildContext context) {
    final color = onTap == null
        ? AppColors.text.withValues(alpha: 0.45)
        : AppColors.text;
    return Semantics(
      button: true,
      enabled: onTap != null,
      label: semanticLabel,
      child: GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: onTap,
        child: Container(
          width: 44,
          height: 44,
          alignment: Alignment.center,
          decoration: BoxDecoration(
            shape: BoxShape.circle,
            border: Border.all(color: color, width: 2),
          ),
          child: ExcludeSemantics(
            child: DefaultTextStyle(
              style: AppTypography.strong.copyWith(color: color, height: 1),
              child: IconTheme(
                data: IconThemeData(color: color, size: 20),
                child: child,
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class AppRow extends StatelessWidget {
  const AppRow({
    super.key,
    required this.label,
    this.value,
    this.trailing,
    this.onTap,
  });

  final String label;
  final String? value;
  final Widget? trailing;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: onTap != null,
      label: value == null ? label : '$label, $value',
      child: GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: onTap,
        child: Container(
          constraints: const BoxConstraints(minHeight: 56),
          decoration: const BoxDecoration(
            border: Border(bottom: BorderSide(color: AppColors.line)),
          ),
          child: ExcludeSemantics(
            child: Row(
              children: [
                Expanded(child: Text(label, style: AppTypography.strong)),
                if (value != null) Text(value!, style: AppTypography.strong),
                if (trailing != null) trailing!,
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class BoxCard extends StatelessWidget {
  const BoxCard({
    super.key,
    required this.child,
    this.color,
    this.padding = const EdgeInsets.all(16),
  });

  final Widget child;
  final Color? color;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: padding,
      decoration: BoxDecoration(
        color: color ?? AppColors.surface,
        borderRadius: BorderRadius.circular(AppRadius.box),
      ),
      child: child,
    );
  }
}

const sheetCurve = Cubic(0.2, 0.9, 0.25, 1.1);

Future<T?> showAppSheet<T>(
  BuildContext context, {
  required WidgetBuilder builder,
}) {
  final duration = motionDuration(context, 320);
  return showGeneralDialog<T>(
    context: context,
    barrierDismissible: false,
    barrierColor: Colors.transparent,
    barrierLabel: 'Tutup',
    transitionDuration: duration,
    pageBuilder: (context, animation, secondaryAnimation) => builder(context),
    transitionBuilder: (context, animation, secondaryAnimation, child) {
      final scrim = CurvedAnimation(
        parent: animation,
        curve: const Interval(0, 0.625, curve: Curves.easeOut),
      );
      final slide = CurvedAnimation(parent: animation, curve: sheetCurve);
      return Stack(
        children: [
          Positioned.fill(
            child: FadeTransition(
              opacity: scrim,
              child: GestureDetector(
                behavior: HitTestBehavior.opaque,
                onTap: () => Navigator.of(context).maybePop(),
                child: ColoredBox(
                  color: Colors.black.withValues(alpha: 0.67),
                ),
              ),
            ),
          ),
          Align(
            alignment: Alignment.bottomCenter,
            child: SlideTransition(
              position: Tween<Offset>(
                begin: const Offset(0, 1),
                end: Offset.zero,
              ).animate(slide),
              child: Center(
                child: ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 420),
                  child: SizedBox(width: double.infinity, child: child),
                ),
              ),
            ),
          ),
        ],
      );
    },
  );
}

class ToastBubble extends StatelessWidget {
  const ToastBubble({
    super.key,
    required this.message,
    required this.visible,
  });

  final String message;
  final bool visible;

  @override
  Widget build(BuildContext context) {
    final duration = motionDuration(context, 200);
    return IgnorePointer(
      child: AnimatedContainer(
        duration: duration,
        curve: Curves.easeOut,
        transform: Matrix4.translationValues(0, visible ? 0 : 20, 0),
        child: AnimatedOpacity(
          duration: duration,
          opacity: visible ? 1 : 0,
          child: Container(
            padding: const EdgeInsets.all(14),
            decoration: BoxDecoration(
              color: AppColors.text,
              borderRadius: BorderRadius.circular(AppRadius.box),
            ),
            child: Text(
              message,
              style: AppTypography.body.copyWith(color: AppColors.bg),
            ),
          ),
        ),
      ),
    );
  }
}
