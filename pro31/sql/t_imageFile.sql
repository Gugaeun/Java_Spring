-- 30.9 이미지 저장 테이블 (t_board 테이블은 17장에서 생성한 것을 그대로 사용)
CREATE TABLE t_imageFile (
  imageFileNO number(10),
  imageFileName varchar2(50),
  regDate date default sysdate,
  articleNO number(10),
  CONSTRAINT FK_ARTICLENO FOREIGN KEY(articleNO)
    REFERENCES t_board(articleNO) ON DELETE CASCADE
);
