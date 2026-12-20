/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cherry.etude.app.web.files;

import cherry.etude.app.core.online.FunctionId;
import cherry.filespace.FileSpaceManager;
import cherry.filespace.FileSpaces;
import cherry.filespace.InvalidSpacePathException;
import cherry.filespace.SpaceEntry;
import cherry.filespace.SpaceException;
import cherry.filespace.SpacePath;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * ファイルのアップロードとダウンロードの画面（ファイル領域の使い方の例）。
 *
 * <p>機能ID領域（{@code app.file-space.spaces.web-files}）の {@code uploads/} に置く。アップロードは一時領域に受けてから、
 * 検査に通ったものを移す。ダウンロードは、{@link FileSpaceManager} を閉じる前に応答へ書き終える。
 */
@Controller
@RequestMapping("/files")
@FunctionId("web-files")
public class FileController {

    private static final String DIRECTORY = "uploads";
    private static final Set<String> EXTENSIONS = Set.of("txt", "csv");

    private final FileSpaces fileSpaces;

    /**
     * Controller を作る。
     *
     * @param fileSpaces ファイル領域
     */
    public FileController(FileSpaces fileSpaces) {
        this.fileSpaces = fileSpaces;
    }

    /**
     * ファイルの一覧を出す。
     *
     * @param model モデル
     * @return 画面
     */
    @GetMapping
    public String list(Model model) {
        try (FileSpaceManager manager = fileSpaces.openManager()) {
            SpacePath directory = manager.currentSpace().path(DIRECTORY);
            manager.createDirectories(directory);
            List<SpaceEntry> files = manager.listFiles(directory).stream()
                    .filter(e -> e.type() == SpaceEntry.EntryType.FILE)
                    .toList();
            model.addAttribute("files", files);
        }
        return "files";
    }

    /**
     * ファイルを受け取る。一時領域に受け、拡張子を確かめてから {@code uploads/} へ移す。
     *
     * @param file     アップロードされたファイル
     * @param redirect リダイレクト先へ渡す値
     * @return 一覧の画面へのリダイレクト
     * @throws IOException 受け取りに失敗した場合
     */
    @PostMapping
    public String upload(@RequestParam("file") MultipartFile file, RedirectAttributes redirect) throws IOException {
        String name = file.getOriginalFilename();
        if (file.isEmpty() || name == null || name.isBlank()) {
            redirect.addFlashAttribute("error", "ファイルを選んでください");
            return "redirect:/files";
        }
        try (FileSpaceManager manager = fileSpaces.openManager()) {
            SpacePath received = manager.createTempSpace().path("upload.dat");
            try (InputStream in = file.getInputStream(); OutputStream out = manager.newOutputStream(received, false)) {
                in.transferTo(out);
            }
            SpacePath directory = manager.currentSpace().path(DIRECTORY);
            SpacePath target = directory.resolve(name); // ".." や "/" を含む名前は InvalidSpacePathException
            if (!EXTENSIONS.contains(target.extension().toLowerCase(Locale.ROOT))) {
                redirect.addFlashAttribute("error", "受け付ける拡張子は " + EXTENSIONS + " です: " + name);
                return "redirect:/files";
            }
            manager.createDirectories(directory);
            manager.move(received, target);
            redirect.addFlashAttribute("message", "受け取りました: " + name);
        } catch (InvalidSpacePathException e) {
            redirect.addFlashAttribute("error", "ファイル名が正しくありません: " + name);
        } catch (SpaceException e) {
            redirect.addFlashAttribute("error", "受け取れませんでした（同じ名前のファイルがあるかもしれません）: " + name);
        }
        return "redirect:/files";
    }

    /**
     * ファイルを返す。
     *
     * @param name     ファイル名
     * @param response 応答
     * @throws IOException 書き出しに失敗した場合
     */
    @GetMapping("/download")
    public void download(@RequestParam String name, HttpServletResponse response) throws IOException {
        try (FileSpaceManager manager = fileSpaces.openManager()) {
            SpacePath file = manager.currentSpace().path(DIRECTORY).resolve(name);
            try (InputStream in = manager.newInputStream(file)) {
                response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
                response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(name, StandardCharsets.UTF_8).build().toString());
                in.transferTo(response.getOutputStream());
            }
        } catch (SpaceException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
