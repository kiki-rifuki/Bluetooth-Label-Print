import 'package:material_ui/material_ui.dart';

class AppColors {
  static const bg = Color(0xFF161718);
  static const surface = Color(0xFF242526);
  static const text = Color(0xFFF5F5F0);
  static const muted = Color(0xFFAEB1AB);
  static const lime = Color(0xFFBEF04A);
  static const line = Color(0xFF3A3B3C);
}

class AppRadius {
  static const box = 8.0;
  static const sheet = 16.0;
}

class AppTypography {
  static const body = TextStyle(
    fontFamily: 'Karla',
    fontSize: 15,
    height: 1.25,
    color: AppColors.text,
  );
  static const mutedBody = TextStyle(
    fontFamily: 'Karla',
    fontSize: 15,
    height: 1.25,
    color: AppColors.muted,
  );
  static const strong = TextStyle(
    fontFamily: 'Karla',
    fontSize: 15,
    fontWeight: FontWeight.w800,
    height: 1.25,
    color: AppColors.text,
  );
  static const heading = TextStyle(
    fontFamily: 'Karla',
    fontSize: 30,
    fontWeight: FontWeight.w800,
    height: 1.05,
    color: AppColors.text,
  );
  static const logo = TextStyle(
    fontFamily: 'Oswald',
    fontSize: 28,
    fontWeight: FontWeight.w700,
    height: 1.1,
    color: AppColors.text,
  );
}

ThemeData buildAppTheme() {
  return ThemeData(
    brightness: Brightness.dark,
    scaffoldBackgroundColor: AppColors.bg,
    canvasColor: AppColors.bg,
    fontFamily: 'Karla',
    splashFactory: NoSplash.splashFactory,
    splashColor: Colors.transparent,
    highlightColor: Colors.transparent,
    hoverColor: Colors.transparent,
    dividerColor: AppColors.line,
    colorScheme: const ColorScheme.dark(
      primary: AppColors.lime,
      onPrimary: AppColors.bg,
      secondary: AppColors.surface,
      onSecondary: AppColors.text,
      surface: AppColors.bg,
      onSurface: AppColors.text,
      outline: AppColors.line,
    ),
    textTheme: const TextTheme(
      bodyMedium: AppTypography.body,
      bodyLarge: AppTypography.body,
      titleMedium: AppTypography.strong,
      headlineSmall: AppTypography.heading,
    ),
  );
}

Duration motionDuration(BuildContext context, int milliseconds) {
  final disabled = MediaQuery.maybeOf(context)?.disableAnimations ?? false;
  return disabled ? Duration.zero : Duration(milliseconds: milliseconds);
}
