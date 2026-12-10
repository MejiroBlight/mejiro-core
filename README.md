# Mejiro Core

Minecraft 1.21.1 / NeoForge 21.1.x 向けの共通ライブラリ mod です。
複数の mod で共有する API や基盤機能をここに集約します。

このプロジェクト自体は共通機能を提供するための土台です。
開発用ツールとして Structure Rod を登録し、通常のゲームコンテンツは各利用 mod 側で登録します。

### Structure Rod

クリエイティブインベントリの Mejiro Core タブにある開発用アイテムです。
左クリックで Create / Copy / Paste モードを切り替えます。
Create モードでは右クリック位置にジグソウを設置し、スニーク右クリックでは
ストラクチャーブロックを設置します。Copy モードではスニーク右クリックした
ジグソウまたはストラクチャーブロックの設定をコピーし、Paste モードでは
右クリック位置に複製します。貼り付け時のジグソウの向きは設置面とプレイヤーの
向きに応じて決まります。

## 開発

- Java 21 / Kotlin 2.2.20
- ビルド: `.\gradlew.bat build`
- 開発クライアント: `.\gradlew.bat runClient`
- 開発サーバー: `.\gradlew.bat runServer`
- Kotlin の実行環境として Kotlin for Forge 5.9.0 以降が必要です。

実装は `src/main/kotlin` にあり、公開 API はJavaからも利用できます。

## 他の mod から利用する

Mejiro Core の機能を使う mod は、Mejiro Core を依存関係に追加し、
配布時には NeoForge の必須 mod 依存関係として宣言してください。
API は `mejiroblight.mejiro_core` パッケージ以下に配置します。

## マルチブロック API

`mejiroblight.mejiro_core.multiblock.MultiblockPattern` は、3D パターンの
回転・座標変換・初期構築時と稼働中の構造判定に加え、ブロック状態変化時と定期間隔で
登録済み構造を検証し、無効化時に callback を呼び出します。各 mod はセル記号とブロック状態の
照合ルール、callback、および構造成立後のゲーム固有処理を定義します。

`mejiroblight.mejiro_core.multiblock.MultiblockStructure` は構造クラスの基底クラスです。
パターンの登録・追跡・検証 callback と block entity の復元処理を共通化し、
各構造は復元時の固有処理だけを実装します。

## UI API

`mejiroblight.mejiro_core.ui` は、Minecraft の `GuiGraphics` と組み合わせて使う
Java 製の UI ノード／レイアウト API です。`UiComponents` でノードを組み立て、
`UiHost` を Screen に保持して描画・入力を委譲します。ContainerScreen では
`UiContainerScreen<M>` を継承し、`createUi()` からルートノードを返すだけで
初期化・レイアウト・描画・入力が接続されます。

`UiComponents` はインスタンス API です。Mod 内で共有するインスタンスを1つ用意し、
必要ならサブクラスでコンポーネントの既定スタイルを指定してください。
生成時に渡すスタイル Consumer は既定スタイルの後に適用されるため、
指定した項目だけを上書きし、指定していない項目は既定値を引き継ぎます。

```java
public final class ExampleUiComponents extends UiComponents {
    @Override
    protected void configureButtonDefaults(UiStyle.Builder style) {
        style.backgroundColor("#FF574A39")
                .hoverBackgroundColor("#FF766042")
                .textColor("#FFE7D8BF");
    }
}

public final class ExampleUi {
    public static final UiComponents ui = new ExampleUiComponents();
}
```

以降の Java 例は `ExampleUi.ui`、Kotlin 例は `val ui = UiComponents()` を使う想定です。

コンテナは汎用の `div` ノードのみを使います。配置形式は `display`、
flex の向きは `flexDirection`、スクロール／クリッピングは `overflow` スタイルで指定し、
`gap` で間隔を設定します。Flexbox は `flexGrow`／`flexShrink`／`flexBasis`、
`flexWrap`、`justifyContent`、`alignItems`／`alignSelf` に対応します。
コンポーネントのスタイルは
生成関数の先頭引数に渡す Consumer で設定します。
`style.children(childStyle -> ...)` はそのスタイルを持つノードの直下の子に適用します。
子自身のスタイル Consumer の後に適用されるため、同じ項目を設定した場合は
`children` 側の値が優先されます。孫ノードには自動で伝播しません。
Button のラベルには文字列のほか `Component` も渡せます。
動的な `Supplier<Component>` には `buttonComponent` を使います。
入力部品として `textField`、`slider`、`radio`、`selectBox` も利用できます。
値は Supplier で読み取り、ユーザー操作時に Consumer などの callback へ通知します。
`selectBox` の選択肢は `List<Component>`、選択値は0始まりの index です。
各部品の内部要素は生成後の fluent API からスタイリングできます。
Button は `labelStyle`、TextField は `textStyle`／`placeholderStyle`、
Slider は `trackStyle`／`thumbStyle`、Radio は `markerStyle`／`labelStyle`、
SelectBox は `controlStyle`／`labelStyle`／`optionStyle`／`arrowStyle` を使います。
ProgressBar は `trackStyle` と `fillStyle`、slot grid は `slotStyle` で設定できます。

```java
ui.button("Apply", event -> {})
        .labelStyle(style -> style.fontSize(12).textColor("#FFFFDD88"));
ui.textField(() -> name, value -> name = value, Component.literal("Name"))
        .textStyle(style -> style.textColor("#FFFFFFFF"))
        .placeholderStyle(style -> style.textColor("#FF888888"));
ui.slider(0, 1, () -> volume, value -> volume = value)
        .trackStyle(style -> style.height(6).backgroundColor("#FF333333"))
        .thumbStyle(style -> style.width(12).rounded(6).backgroundColor("#FF66AAFF"));
ui.slotGrid(menuSlots, 9)
        .slotStyle(style -> style.flexShrink(0f));
```

`UiContainerScreen` は TextField などへのキー入力を自動で転送します。
独自 Screen で `UiHost` を使う場合は、`keyPressed` と `charTyped` も転送してください。

```java
public final class ExampleScreen extends UiContainerScreen<ExampleMenu> {
    private static final UiComponents ui = ExampleUi.ui;
    private int progress;
    private String name = "";
    private double volume = 0.5;
    private boolean enabled;
    private int selectedMode;

    public ExampleScreen(ExampleMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected UiNode<?> createUi() {
        return ui.div(
                style -> style.display(Display.FLEX)
                        .flexDirection(FlexDirection.COLUMN)
                        .padding(8)
                        .gap(4),
                ui.state(
                        menu::progress,
                        style -> style.display(Display.FLEX)
                                .flexDirection(FlexDirection.COLUMN)
                                .gap(4),
                        ui.text(
                                style -> style.height(14),
                                () -> "Progress: " + menu.progress())),
                ui.div(
                        style -> style.display(Display.FLEX)
                                .flexDirection(FlexDirection.ROW)
                                .gap(4)
                                .children(childStyle -> childStyle.textColor("#FFE7D8BF")),
                        ui.button("Play", event -> play()),
                        ui.button("Stop", event -> stop())),
                controls()
        );
    }

    private UiNode<?> controls() {
        return ui.div(
                ui.textField(
                        () -> name,
                        value -> name = value,
                        Component.literal("Name")),
                ui.slider(0, 1, () -> volume, value -> volume = value),
                ui.radio(
                        "Enabled",
                        () -> enabled,
                        () -> enabled = true),
                ui.selectBox(
                        List.of(Component.literal("Easy"), Component.literal("Hard")),
                        () -> selectedMode,
                        index -> selectedMode = index));
    }
}
```

### Polling state と再構築

`ui.state(polling, style, children...)` はリアクティブUIの基盤です。
`polling` には `Supplier<?>` を1つ、または `Supplier<?>[]` を渡します。
第二引数以降は `div` と同じ形式で、任意のスタイル Consumer と直接の子ノードを渡します。
`UiHost` は描画・入力の前に、現在ツリー上にある `StateNode` の polling 値を確認します。
値が `equals` で異なる場合、子ノードは作り直さずにレイアウトを更新します。
同時に State 自身と子孫ノードに設定されたスタイル Consumer を再評価します。
このため、Consumer 内で polling 値を参照する背景色や文字色なども更新されます。
`node.style(UiStyle)` で直接設定した固定スタイルには再評価用 Consumer がないため対象外です。
子のテキストやラベルなど変化する値は、引き続きそれぞれの Supplier から読み取ってください。

```java
UiNode<?> counter = ui.state(
        () -> count,
        style -> style.display(Display.FLEX)
                .flexDirection(FlexDirection.COLUMN)
                .gap(4),
        ui.text(() -> "Count: " + count),
        ui.button("+1", event -> count++));

UiNode<?> combined = ui.state(
        new Supplier<?>[] {menu::progress, menu::isCrafting},
        style -> style.display(Display.FLEX),
        ui.text(
                () -> menu.isCrafting() ? "Working: " + menu.progress() : "Idle"));
```

Supplier はクライアント側で安全かつ軽量に読み取れる値を返し、副作用を持たせないでください。
`List`、`Set`、`Map`、配列は
値比較用にスナップショットされます。`ItemStack` はコピーして比較します。
その他の可変オブジェクトは、Supplier から比較可能なコピーを返してください。

通常の Java フィールドや同期済みメニューデータも、Supplier から読めば監視できます。
明示的な `UiState` や依存式の自動追跡は使わず、値の変更をポーリングで検出します。
UIに影響するフィールドの変更はクライアントのUIスレッドで行ってください。

### 条件とリスト

`condition` と `each` は polling state を内部で使います。
条件が変わると選択中の子ノードを切り替え、リストが変わると項目ノードを作り直します。
`each(items, style, factory)` はリストまたは `Supplier<List<T>>` を受け取り、
factory に要素と 0 始まりの index を渡します。リストが変わると項目ノードを再生成します。

```java
UiNode<?> content = ui.div(
        style -> style.display(Display.FLEX)
                .flexDirection(FlexDirection.COLUMN)
                .gap(4),
        ui.condition(
                () -> showDetails,
                        style -> style.display(Display.FLEX)
                                .flexDirection(FlexDirection.COLUMN),
                        ui.text("Details"))
                        .conditionElse(ui.text("Hidden")),
        ui.each(
                () -> entries,
                style -> style.display(Display.FLEX)
                        .flexDirection(FlexDirection.COLUMN)
                        .overflowY(Overflow.SCROLLABLE),
                (entry, index) -> ui.text(index + ": " + entry)));
```

`ui.div(style, children...)` が唯一のレイアウトコンテナです。
既定は縦方向の `BLOCK` 配置です。横並びや flex 配分には
`display(Display.FLEX).flexDirection(FlexDirection.ROW)` を、縦方向の flex 配置には
`display(Display.FLEX).flexDirection(FlexDirection.COLUMN)` を指定します。
flex item は既定で `flexGrow(0)`、`flexShrink(1)`、`flexBasis(-1)`（内容サイズ）です。
縮小は主軸の padding と margin を残して行います。`.flexWrap(FlexWrap.WRAP)` で
項目を複数行／列に折り返し、`.justifyContent(...)` で主軸、
`.alignItems(...)` または子側の `.alignSelf(...)` で交差軸を整列できます。
交差軸整列は `STRETCH`（既定）、`FLEX_START`、`CENTER`、`FLEX_END`、
主軸整列は `FLEX_START`（既定）、`FLEX_END`、`CENTER`、`SPACE_BETWEEN`、
`SPACE_AROUND`、`SPACE_EVENLY` です。
折り返しなしの flex では、交差軸の `STRETCH` は親の padding を除いた領域に合わせます。
明示サイズや最小サイズが領域を超える場合は、はみ出すことがあります。
`.minWidth(...)`／`.maxWidth(...)` と `.minHeight(...)`／`.maxHeight(...)` で
内容領域のサイズ制約を設定できます。最小値の既定は 0、最大値の `-1` は上限なしです。
最小値が最大値を超える場合は最小値を優先します。
`overflow(Overflow.HIDDEN)` は両軸をクリップし、
`overflowY(Overflow.SCROLLABLE)` などで対象軸をスクロールできます。
スクロール可能な軸は scrollbar の track 幅だけ gutter を確保し、内容領域の外側に
スクロールバーを表示します。スクロール可能な内容が viewport を超えると track と thumb が描画されます。
thumb のドラッグと track のクリックで移動でき、縦軸は従来どおりマウスホイールでも操作できます。
`scrollbar(ScrollbarPart.SLIDER, style -> ...)` と
`scrollbar(ScrollbarPart.THUMB, style -> ...)` で track と thumb を個別にスタイリングできます。
縦スクロールバーの幅は slider の `width`、横スクロールバーの高さは `height` で設定します。
対応する thumb の幅／高さは未指定なら track に合わせます。

```java
style -> style.overflowY(Overflow.SCROLLABLE)
        .scrollbar(ScrollbarPart.SLIDER,
                slider -> slider.width(8).backgroundColor("#66333333"))
        .scrollbar(ScrollbarPart.THUMB,
                thumb -> thumb.backgroundColor("#FFAAAAAA")
                        .hoverBackgroundColor("#FFFFFFFF"))
```

`state`、`condition`、`each` も同じスタイル指定で子要素を配置します。
角を丸めるには `.rounded(radius)` を使います。引数なしの `.rounded()` は半径 4 です。
背景色と枠線の角に適用され、既定値 0 は角丸なしです。

テキスト、ラベル、アイテムは Supplier を直接受け取れるため、値だけが変わる場合は
ノードを再生成する必要はありません。スタイルや表示／有効状態、子ツリーの構成を
変化に合わせて更新する場合は、そのノードを該当する polling を持つ `state` の
子として構成してください。条件による子ノード切り替えには
`condition(...).conditionElse(...)`、リスト項目の生成には `each` を使います。
`visible(false)` は描画と入力を止めますが、レイアウト上の領域は維持します。

flex 配置、動的テキスト、クリック／ホバーイベント、スクロール領域のクリッピングを提供します。
既存の mod 画面はこの API へ自動移行しません。
背景色・文字色・枠線色は `#RRGGBB` または `#AARRGGBB` 形式のカラーコード文字列で指定します。
任意のノードには `.tooltip(Component.literal("説明"))` または
`.tooltip(() -> List.of(...))` でツールチップを設定できます。`ItemNode` は既定で
ItemStack のツールチップを表示し、同じ `.tooltip(...)` 設定で内容を置き換えられます。

### Container のスロット

`UiSlotMenu` のサブクラスで `addUiSlot(id, container, index)` を呼び出すと、
Menu のスロット登録と画面から参照する名前を一か所に定義できます。
`ui.slot(menu.uiSlot(id))` を UI ツリーに配置すると、
`UiContainerScreen` がレイアウト後にノードの位置を Menu のスロットへ反映します。
従って Screen 側で座標を重複して指定する必要はありません。アイテムの保持や
クリック／ドラッグ処理はバニラの Menu と Screen が引き続き担当します。
複数スロットには `ui.slotGrid(slots, columns)` を使えます。
`ui.playerInventory(slots)` は Menu に登録済みのプレイヤースロット36個を
受け取り、main inventory の27個に続いて hotbar の9個を4pxの間隔で配置します。
どちらも渡す `Slot` は Menu に登録済みのものを、表示順に指定してください。
slot は既定で `padding(1)`、背景色 `#FF51473D`、枠線 `#FF1B1815`（幅1px）です。
`ui.slot(slot, child)` または `.add(child)` でアイコンなどの子ノードを追加できます。
子ノードは slot の padding 内に中央配置されます。
スロットにアイテムがある場合は、hover 時にその ItemStack の tooltip を表示します。
`.slotStyle(style -> ...)` でグリッド内の全スロットに共通スタイルを適用できます。

```java
public final class ExampleMenu extends UiSlotMenu {
    public static final String INPUT_SLOT = "input";

    public ExampleMenu(MenuType<?> type, int containerId, Container container) {
        super(type, containerId);
        addUiSlot(INPUT_SLOT, container, 0);
    }
}

@Override
protected UiNode<?> createUi() {
    return ui.div(
            style -> style.display(Display.FLEX)
                    .flexDirection(FlexDirection.ROW)
                    .gap(4),
            ui.slot(menu.uiSlot(ExampleMenu.INPUT_SLOT)));
}
```

In-game のコンテナサンプルは `/mejiro_core ui_slots`、state やリストなどの UI テスト画面は
`/mejiro_ui_test` で開けます。テスト画面を開くキー割り当てはありません。
サンプル Menu は `ContainerData` を `addDataSlots` に登録し、サーバー側で進行度を更新します。
クライアント UI は `menu.progress()` を `ui.progressBar` とテキストの Supplier から読み、
Menu の標準同期を通じて値を表示します。実際の機械では Menu のデータを Block Entity から
読み取るようにし、クライアント側では同期された Menu の値だけを参照してください。

```kotlin
val ui = UiComponents()
ui.progressBar(menu::progress, menu::processDuration)
ui.text { "Progress: ${menu.progress()} / ${menu.processDuration()}" }
ui.text(Component.translatable("gui.example.formatted_label"))
ui.textComponent { Component.translatable("gui.example.dynamic_formatted_label") }
ui.slotGrid(menuSlots, 3)
ui.playerInventory(playerInventorySlots)
```
