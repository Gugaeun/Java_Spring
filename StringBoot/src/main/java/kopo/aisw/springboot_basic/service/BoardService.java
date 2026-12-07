package kopo.aisw.springboot_basic.service;

import kopo.aisw.springboot_basic.domain.Board;
import kopo.aisw.springboot_basic.domain.Criteria;
import kopo.aisw.springboot_basic.mapper.BoardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {
    private final BoardMapper boardMapper;

    public void saveBoard(Board board) { boardMapper.save(board); }

    public Board getBoardById(Long boardId) {
        boardMapper.updateViewCount(boardId);
        return boardMapper.findById(boardId);
    }

    public List<Board> getAllBoards() { return boardMapper.findAll(); }
    public void updateBoard(Board board) { boardMapper.update(board); }
    public void deleteBoard(Long boardId) { boardMapper.delete(boardId); }
    public List<Board> getListWithPaging(Criteria cri) { return boardMapper.getListWithPaging(cri); }
    public int getTotalCount(Criteria cri) { return boardMapper.getTotalCount(cri); }
}
