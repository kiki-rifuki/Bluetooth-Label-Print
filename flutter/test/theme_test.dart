import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:labelprint/theme.dart';

void main() {
  test('token warna dan radius sesuai DESIGN.md', () {
    expect(AppColors.bg, const Color(0xFF161718));
    expect(AppColors.surface, const Color(0xFF242526));
    expect(AppColors.text, const Color(0xFFF5F5F0));
    expect(AppColors.muted, const Color(0xFFAEB1AB));
    expect(AppColors.lime, const Color(0xFFBEF04A));
    expect(AppColors.line, const Color(0xFF3A3B3C));
    expect(AppRadius.box, 8);
    expect(AppRadius.sheet, 16);
  });

  test('tema membuang splash Material dan memakai Karla', () {
    final theme = buildAppTheme();
    expect(theme.splashFactory, NoSplash.splashFactory);
    expect(theme.highlightColor, Colors.transparent);
    expect(theme.scaffoldBackgroundColor, AppColors.bg);
    expect(AppTypography.body.fontFamily, 'Karla');
    expect(theme.colorScheme.primary, AppColors.lime);
  });
}
