package kopo.aisw.springboot_basic.controller;

import kopo.aisw.springboot_basic.domain.Board;
import kopo.aisw.springboot_basic.domain.Criteria;
import kopo.aisw.springboot_basic.domain.PageDTO;
import kopo.aisw.springboot_basic.service.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {
    private final BoardService boardService;

    @GetMapping("/list")
    public String list(Criteria cri, Model model) {
        cri.setPageNum(Math.max(1, cri.getPageNum()));
        cri.setAmount(Math.max(1, Math.min(100, cri.getAmount())));
        model.addAttribute("boards", boardService.getListWithPaging(cri));
        model.addAttribute("pageMaker", new PageDTO(cri, boardService.getTotalCount(cri)));
        return "board/list";
    }

    @GetMapping("/write")
    public String writeForm() { return "board/write"; }

    @PostMapping("/write")
    public String write(Board board, Authentication auth) {
        board.setUserId(auth.getName());
        boardService.saveBoard(board);
        return "redirect:/board/list";
    }

    @GetMapping("/view/{boardId}")
    public String view(@PathVariable Long boardId, Model model) {
        model.addAttribute("board", boardService.getBoardById(boardId));
        return "board/view";
    }

    @GetMapping("/edit/{boardId}")
    public String editForm(@PathVariable Long boardId, Model model) {
        model.addAttribute("board", boardService.getBoardById(boardId));
        return "board/edit";
    }

    @PostMapping("/edit/{boardId}")
    public String edit(@PathVariable Long boardId, Board board) {
        board.setBoardId(boardId);
        boardService.updateBoard(board);
        return "redirect:/board/view/" + boardId;
    }

    @PostMapping("/delete/{boardId}")
    public String delete(@PathVariable Long boardId) {
        boardService.deleteBoard(boardId);
        return "redirect:/board/list";
    }
}
