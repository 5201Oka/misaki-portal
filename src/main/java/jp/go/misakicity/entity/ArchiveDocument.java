package jp.go.misakicity.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//各種アノテーション
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ArchiveDocument {
	//各文書一件分が持つフィールドの定義
	private String id;					//文書ID
	private String docCode;				//文書コード
	private String title;				//文書のタイトル
	private int clearanceLevel;			//文書の機密レベル
	private String themeColor;			//画面の配色テーマ
	private String contentHtml;			//通常時の文書本文
	private String revealedContentHtml;	//黒塗り解除後に表示する本文(解除対象がない場合はnull)
	private int revealRequiredLevel;	//黒塗りを解除するために必要なレベル
	private String keywords;			//検索でヒットさせるキーワード
	
	//現在の到達レベルを受け取って、表示すべき本文を判別するメソッド
	public String getDisplayContent(int currentLevel) {
		//到達レベルが、必要レベル以上かつ黒塗り解除後本文がnullではない
		if (currentLevel >= revealRequiredLevel && revealedContentHtml != null) {
			//黒塗り解除後の本文を返す
			return this.revealedContentHtml;
		}
		//レベル未達の場合は、通常時の本文
		return contentHtml;
	}
}
