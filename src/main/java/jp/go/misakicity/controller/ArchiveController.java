package jp.go.misakicity.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jp.go.misakicity.entity.ArchiveDocument;
import jp.go.misakicity.service.ArchiveService;

@RestController
@RequestMapping("/api/documents")
public class ArchiveController {
	//ArchiveServiceをDI
	private final ArchiveService archiveService;

	//コンストラクタ（インスタンスを受け取ってインジェクション）
	public ArchiveController(ArchiveService archiveService) {
		this.archiveService = archiveService;
	}

	// GETリクエストのパス末尾を {id} として受け取る
	@GetMapping("/{id}")
	// URLパスの {id} 部分をメソッド引数の id にバインドする
	public ResponseEntity<ArchiveDocument> getDocumentById(@PathVariable String id) {
		//Service層にID検索をさせ、見つかった文書(ID)を変数に代入
		ArchiveDocument foundDoc = archiveService.findById(id);
		
		//文書があるかどうかの判定
		//nullでなければ
		if (foundDoc != null) {
			//文書が見つかった場合、文書データを返す
			return ResponseEntity.ok(foundDoc);
		}
		//nullだったら、404を返す
		return ResponseEntity.notFound().build();
	}

	/* 指定された文書IDと到達レベルに応じた表示用本文を返すメソッド */
	@GetMapping("/{id}/content")
	public ResponseEntity<String> getDocumentContent(
			//URLパスの{id}を受け取る
			@PathVariable String id,
			// level を受け取る（指定がなければ 0 とみなす）
			@RequestParam(defaultValue = "0") int level) {
		//Servise層からIDに一致する文書を探す
		ArchiveDocument foundDoc = archiveService.findById(id);

		// 文書が見つかった場合
		if (foundDoc != null) {
			//到達レベルに応じた本文を取得する
			String content = foundDoc.getDisplayContent(level);
			// HTTP 200 OK と一緒に本文文字列を返す
			return ResponseEntity.ok(content);
		}
		//見つからなかった場合は、HTTPステータス404を返す
		return ResponseEntity.notFound().build();
	}

	// GET の /search パスメソッド
	@GetMapping("/search")
	public List<ArchiveDocument> searchDocuments(
			// URLの ?q=... の値を受け取る。指定がなければ空文字 "" 
			@RequestParam(name = "q", defaultValue = "") String query) {

		// Service に検索を任せて、見つかった文書一覧を返す
		return archiveService.search(query);
	}

}
