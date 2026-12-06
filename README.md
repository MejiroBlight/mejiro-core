# Mejiro Core

Minecraft 1.21.1 / NeoForge 21.1.x 向けの共通ライブラリ mod です。
複数の mod で共有する API や基盤機能をここに集約します。

このプロジェクト自体は共通機能を提供するための土台であり、
ブロック・アイテム・クリエイティブタブなどのゲームコンテンツは登録しません。

## 開発

- Java 21
- ビルド: `.\gradlew.bat build`
- 開発クライアント: `.\gradlew.bat runClient`
- 開発サーバー: `.\gradlew.bat runServer`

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
初期化・レイアウト・描画・クリック／マウス移動／スクロール入力が接続されます。
各コンポーネントのスタイルは、生成関数の先頭引数に渡す Consumer で設定します。
`UiComponents.row(...)` と `column(...)` は子要素を順番に配置し、`gap` と `flexGrow`
で間隔や余白の分配を指定します。重ね合わせが必要な箇所には `box(...)` を使い、
通常の配置は座標ではなく親子関係とスタイルで表現できます。

```java
public final class ExampleScreen extends UiContainerScreen<ExampleMenu> {
    private final UiState<String> title = new UiState<>("Instrument");

    public ExampleScreen(ExampleMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected UiNode<?> createUi() {
        return UiComponents.column(
                style -> style.padding(8).gap(4),
                UiComponents.text(title),
                UiComponents.row(
                        UiComponents.button("Play", event -> play()),
                        UiComponents.button("Stop", event -> stop())
                )
        );
    }
}
```

`UiState<T>` は値の変更を通知する状態です。UIコンポーネントに渡す式の評価中に
`UiState.get()` を呼ぶと、その状態が自動追跡されます。状態変更時には依存する値や条件だけを再評価し、
必要なレイアウトを更新します。ノードを作り直す必要はありません。
スタイル Consumer 内の `UiState.get()`、`visible(...)`、`enabled(...)`、ツールチップも
同じ方法で追跡できます。
`visible(false)` は描画と入力を止めますが、レイアウト上の領域は維持します。
通常のラムダ形式の `StateGetter` でも、評価中に `UiState.get()` を呼べば追跡されます。
`UiState` を読まない外部データは自動検知できないため、変更時に状態へ反映してください。
追跡対象の式は状態を読むだけにし、副作用を持たせないでください。状態変更は UI のメインスレッドで行ってください。

イベント通知のないJavaフィールドや同期済みメニューデータは、`UiState.polling(...)` で読み取り元を
登録できます。表示中のUIが依存している読み取り元を `UiHost` が描画前に一度ずつ確認し、
値が変わった場合だけ依存ノードを更新します。`Supplier` はクライアント側で安全かつ軽量に
読み取れる値を返してください。可変オブジェクトは前フレームの値と比較できるよう、
コピー関数も指定してください。

```java
UiState<Integer> progress = UiState.polling(menu::progress);
UiState<ItemStack> preview = UiState.polling(
        () -> inventory.getItem(0),
        ItemStack::copy);

UiNode<?> ui = UiComponents.column(
        UiComponents.text(() -> "Progress: " + progress.get()),
        UiComponents.item(() -> preview.get()));
```

```java
UiState<Integer> count = new UiState<>(0);
UiState<Boolean> showDetails = new UiState<>(true);

UiNode<?> details = UiComponents.column(
        UiComponents.text(() -> "Count: " + count.get()),
        UiComponents.when(
                () -> showDetails.get() && count.get() > 0,
                () -> UiComponents.text("Details")));

count.set(1);
showDetails.set(false);
```

ノード構成も `when`／`whenElse` と `each`／`eachRow` で状態に応じて差し替えられます。
条件分岐は切り替わった側の supplier だけを評価します。`each` はリスト更新時に反復部分の
子ノードを作り直します。`eachKeyed`／`eachKeyedRow` は一意なキーで既存ノードを再利用し、
各項目の `UiState<T>` を更新します。どちらもリストは変更時に新しい値を `set(...)` してください。

```java
UiState<Boolean> showDetails = new UiState<>(false);
UiState<List<String>> entries = new UiState<>(List.of("A", "B"));

UiNode<?> content = UiComponents.column(
        UiComponents.whenElse(
                () -> showDetails.get(),
                () -> UiComponents.text("Details"),
                () -> UiComponents.text("Hidden")),
        UiComponents.each(
                () -> entries.get(),
                entry -> UiComponents.text(entry)));

showDetails.set(true);
entries.set(List.of("A", "B", "C"));
```

キー付き反復では、項目ノードを同じキーの間は維持できます。
項目データを表示する式は `item.get()` を読むため、同一キーのデータ更新も追跡されます。

```java
UiComponents.eachKeyed(
        () -> entries.get(),
        Entry::id,
        item -> UiComponents.text(() -> item.get().name()));
```

`UiHost` を直接利用する場合は、Screen の `init`（および画面サイズ変更時）で
`ui.layout(x, y, width, height)` を呼び、描画と入力をそれぞれ委譲します。
画面破棄時には `ui.dispose()` を呼び、状態購読を解除してください。
`UiContainerScreen` では、ノードのサイズや配置に影響する状態を変更した場合に
`layoutUi()` を呼び出してください。
行／列の flex 配置、重ね合わせ、動的テキスト、クリック／ホバーイベント、
スクロール領域のクリッピングを提供します。既存の mod 画面はこの API へ自動移行しません。
背景色・文字色・枠線色は `#RRGGBB` または `#AARRGGBB` 形式のカラーコード文字列で指定します。
任意のノードには `.tooltip(Component.literal("説明"))` または
`.tooltip(() -> List.of(...))` でツールチップを設定できます。`ItemNode` は既定で
ItemStack のツールチップを表示し、同じ `.tooltip(...)` 設定で内容を置き換えられます。
