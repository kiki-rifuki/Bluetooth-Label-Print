import 'package:material_ui/material_ui.dart';

import 'components.dart';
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

  void _go(AppPage page) {
    if (_page == page) return;
    setState(() => _page = page);
  }

  @override
  Widget build(BuildContext context) {
    final home = _page == AppPage.home;
    final duration = motionDuration(context, 220);
    return Scaffold(
      backgroundColor: AppColors.bg,
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 420),
            child: Column(
              children: [
                _Header(home: home, onBack: () => _go(AppPage.home)),
                if (!home)
                  _TabBar(
                    index: _page.index - 1,
                    onSelect: (index) =>
                        _go(AppPage.values[index + 1]),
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
                            ? const _HomeView()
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
    );
  }
}

class _Header extends StatelessWidget {
  const _Header({required this.home, required this.onBack});

  final bool home;
  final VoidCallback onBack;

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
          const RoundButton(
            semanticLabel: 'Bluetooth',
            child: Text('BT'),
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
  const _HomeView();

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(20),
      child: Column(
        children: [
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
