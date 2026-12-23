import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:labelprint/app.dart';

void main() {
  testWidgets('home skeleton menampilkan header dan state kosong',
      (tester) async {
    await tester.pumpWidget(const LabelprintApp());
    expect(find.text('LABELPRINT'), findsOneWidget);
    expect(find.text('Belum ada label'), findsOneWidget);
    expect(find.text('Tambah PDF buat mulai.'), findsOneWidget);
    expect(find.text('TAMBAH PDF'), findsOneWidget);
    expect(find.text('Label'), findsNothing);
  });

  testWidgets('tab setelan berpindah halaman dan garis indikator',
      (tester) async {
    await tester.pumpWidget(
      const MaterialApp(home: AppShell(initialPage: AppPage.label)),
    );
    expect(find.text('Label'), findsNWidgets(2));
    expect(find.text('Potong'), findsOneWidget);
    expect(find.text('Bitmap'), findsOneWidget);

    final indicator = find.byType(AnimatedAlign);
    expect(
      tester.widget<AnimatedAlign>(indicator).alignment,
      const Alignment(-1, 0),
    );

    await tester.tap(find.text('Potong'));
    await tester.pumpAndSettle();
    expect(
      tester.widget<AnimatedAlign>(indicator).alignment,
      const Alignment(0, 0),
    );
    expect(find.text('Potong'), findsNWidgets(2));

    await tester.tap(find.text('Bitmap'));
    await tester.pumpAndSettle();
    expect(
      tester.widget<AnimatedAlign>(indicator).alignment,
      const Alignment(1, 0),
    );
    expect(find.text('Bitmap'), findsNWidgets(2));

    await tester.tap(find.text('←'));
    await tester.pumpAndSettle();
    expect(find.text('Belum ada label'), findsOneWidget);
  });
}
