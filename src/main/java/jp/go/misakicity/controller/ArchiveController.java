package jp.go.misakicity.controller;

import java.util.List;
import java.util.Optional;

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
	public Optional<ArchiveDocument> getDocumentById(@PathVariable String id) {
		//Service層にID検索をさせ、見つかった文書(ID)を返す
		return archiveService.findById(id);
	}

	@GetMapping("/{id}/content")
	public String getDocumentContent(
			@PathVariable String id,
			// level を受け取る（指定がなければ 0 とみなす）
			@RequestParam(defaultValue = "0") int level) {
		//指定されたidで文書を探す
		Optional<ArchiveDocument> docOpt = archiveService.findById(id);

		// 2. 文書が見つかった場合、levelに応じた本文をgetDisplayContentで取り出して返す
		//    見つからなかった場合は、分かりやすいメッセージを返す（後でHTTPステータス404に整える）
		if (docOpt.isPresent()) {
			return docOpt.get().getDisplayContent(level);
		}
		//見つからなかった場合は、分かりやすいメッセージを返す（後でHTTPステータス404に整える）
		return "指定された文書が見つかりません：" + id;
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
