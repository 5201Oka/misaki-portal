package jp.go.misakicity.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import jp.go.misakicity.entity.ArchiveDocument;

@Service
public class ArchiveService {
	//仮の文書データを保持するリスト（※あとでMySQL+Repositoryに書き換える）
	private final List<ArchiveDocument> documents = new ArrayList<>();

	//コンストラクタ
	public ArchiveService() {
		//サンプルの ArchiveDocument インスタンスを add
		documents.add(new ArchiveDocument(
				"DOC-003", // id: 文書ID
				"NEWS-CIVIC-2026", // docCode: 文書コード
				"テスト文書", // title: タイトル
				0, // clearanceLevel: 閲覧に必要な機密レベル
				"normal", // themeColor: 配色テーマ
				"通常時（level=2以下）：まじやベー", // contentHtml: レベル未達や解除版がないときに返る本文
				"解除後（level=3以上）：黒塗りが消えた！", // revealedContentHtml: 解除条件を満たしたときに返る本文
				3, // revealRequiredLevel: この値（3）以上の level が来ると解除される
				"テスト,黒塗り" // keywords: 検索キーワード
		));
	}

	//指定された文書IDに一致する文書を探して返すメソッド
	public Optional<ArchiveDocument> findById(String id) {
		// documents リストから要素を1件ずつ取り出して調べる処理
		for (ArchiveDocument doc : documents) {
			// 取り出した文書のIDと、探したい id が一致するか確認する
			if (doc.getId().equals(id)) {
				// 一致した文書をOptionalに包んで返す
				return Optional.of(doc);
			}
		}
		//最後まで見つからなかった場合、空のOptionalを返す
		return Optional.empty();
	}

	// 検索ワード（String query）を受け取り、ヒットした文書一覧（List<ArchiveDocument>）を返すメソッドを定義する
	public List<ArchiveDocument> search(String query) {
		// 見つかった文書を入れるためのリストを用意する
		List<ArchiveDocument> result = new ArrayList<>();

		// 検索ワードがnullまたは空白のみなら、そのまま空のリストを返す
		if (query == null || query.trim().isEmpty()) {
			return result;
		}
		// 検索ワードをスペース（半角・全角）で区切って配列にする
		String[] words = query.trim().split("\\s+");

		// 保持している文書リスト（documents）を1件ずつ順番に取り出すループを始める
		for (ArchiveDocument doc : documents) {
			// 文書の keywords が null なら検索対象外として次の文書へ進む
			if (doc.getKeywords() == null) {
				continue;
			}
			// 文書側の keywords を小文字に変換して保持する（大文字・小文字の揺れを防ぐため）
			String docKeywordsLower = doc.getKeywords().toLowerCase();

			// すべての検索ワードが含まれているかを記録する変数を用意(最初はtrue）
			boolean isAllMatched = true;

			// 分割した検索ワードの配列を1つずつ順番に取り出すループを始める
			for (String word : words) {
				// 検索ワードを小文字に変換する
				String targetWord = word.toLowerCase();
				// 文書の keywords にこの検索ワードが含まれていなければ、
				//boolean 変数を false にして内側のループを抜ける
				if (!docKeywordsLower.contains(targetWord)) {
					isAllMatched = false;
					break;
				}
			}
			// すべての検索ワードが含まれていた場合だけ、結果リストに追加する
			if (isAllMatched) {
				result.add(doc);
			}
		}
		// 集めた結果リストを返す
		return result;

	}

}
