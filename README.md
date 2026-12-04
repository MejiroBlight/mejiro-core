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
`UiHost` を Screen または ContainerScreen に保持して描画・入力を委譲します。

```java
UiNode<?> root = UiComponents.column(
        UiComponents.text("Instrument"),
        UiComponents.row(
                UiComponents.button("Play", event -> play()),
                UiComponents.button("Stop", event -> stop())
        )
).style(UiStyle.builder().padding(8).gap(4).build());
UiHost ui = new UiHost(root);
```

Screen の `init`（および画面サイズ変更時）で `ui.layout(x, y, width, height)` を呼び、
`render` から `ui.render(...)`、クリック・マウス移動・スクロール処理からそれぞれ
`mouseClicked(...)`、`mouseMoved(...)`、`mouseScrolled(...)` を呼び出します。
ノードのサイズや配置に影響する状態を変更した場合は、再度 `layout` を実行してください。
行／列の flex 配置、重ね合わせ、動的テキスト、クリック／ホバーイベント、
スクロール領域のクリッピングを提供します。既存の mod 画面はこの API へ自動移行しません。
