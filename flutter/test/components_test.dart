import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:labelprint/components.dart';
import 'package:labelprint/theme.dart';

Widget host(Widget child, {bool reduceMotion = false}) {
  return MaterialApp(
    theme: buildAppTheme(),
    builder: (context, content) => MediaQuery(
      data: MediaQuery.of(context).copyWith(disableAnimations: reduceMotion),
      child: content!,
    ),
    home: Scaffold(body: child),
  );
}

void main() {
  testWidgets('CTA setinggi 56, tekan menggeser dan menekan callback',
      (tester) async {
    var taps = 0;
    await tester.pumpWidget(
      host(
        Center(
          child: SizedBox(
            width: 300,
            child: CtaButton(label: 'PRINT', onPressed: () => taps++),
          ),
        ),
      ),
    );
    final cta = find.byType(CtaButton);
    expect(tester.getSize(cta).height, 56);

    final gesture = await tester.startGesture(tester.getCenter(cta));
    await tester.pump(const Duration(milliseconds: 80));
    final pressed = tester.widget<AnimatedContainer>(
      find.descendant(of: cta, matching: find.byType(AnimatedContainer)),
    );
    expect(pressed.transform!.getTranslation().x, closeTo(3, 0.001));
    expect(pressed.transform!.getTranslation().y, closeTo(4, 0.001));

    await gesture.up();
    await tester.pumpAndSettle();
    expect(taps, 1);
  });

  testWidgets('CTA loading menampilkan spin dan menolak tap', (tester) async {
    var taps = 0;
    await tester.pumpWidget(
      host(
        Center(
          child: SizedBox(
            width: 300,
            child: CtaButton(
              label: 'PRINT',
              loading: true,
              onPressed: () => taps++,
            ),
          ),
        ),
      ),
    );
    expect(find.byType(CircularProgressIndicator), findsOneWidget);
    final spinner = tester.widget<CircularProgressIndicator>(
      find.byType(CircularProgressIndicator),
    );
    expect(spinner.strokeWidth, 3);
    await tester.tap(find.byType(CtaButton));
    expect(taps, 0);
  });

  testWidgets('durasi animasi nol saat reduce motion', (tester) async {
    await tester.pumpWidget(
      host(
        Center(
          child: SizedBox(
            width: 300,
            child: CtaButton(label: 'PRINT', onPressed: () {}),
          ),
        ),
        reduceMotion: true,
      ),
    );
    final animated = tester.widget<AnimatedContainer>(
      find.descendant(
        of: find.byType(CtaButton),
        matching: find.byType(AnimatedContainer),
      ),
    );
    expect(animated.duration, Duration.zero);
  });

  testWidgets('tombol bulat 44 dan row minimal 56 bisa ditekan',
      (tester) async {
    var roundTaps = 0;
    var rowTaps = 0;
    await tester.pumpWidget(
      host(
        Column(
          children: [
            RoundButton(
              semanticLabel: 'About',
              onTap: () => roundTaps++,
              child: const Text('i'),
            ),
            SizedBox(
              width: 300,
              child: AppRow(
                label: 'Lebar label',
                value: '100',
                onTap: () => rowTaps++,
              ),
            ),
          ],
        ),
      ),
    );
    expect(tester.getSize(find.byType(RoundButton)), const Size(44, 44));
    expect(tester.getSize(find.byType(AppRow)).height, greaterThanOrEqualTo(56));
    await tester.tap(find.byType(RoundButton));
    await tester.tap(find.byType(AppRow));
    expect(roundTaps, 1);
    expect(rowTaps, 1);
  });
}
