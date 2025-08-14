import entities.Book;
import entities.Borrow;
import entities.Card;
// import entities.Card.CardType;
import queries.*;
import queries.BorrowHistories.Item;
import utils.DBInitializer;
import utils.DatabaseConnector;

// import java.lang.Thread.State;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
// import java.util.ArrayList;

// import javax.xml.crypto.dsig.spec.ExcC14NParameterSpec;

// import org.postgresql.translation.messages_bg;

// import com.google.protobuf.Api;
// import com.mysql.cj.x.protobuf.MysqlxCrud.Find.RowLockOptions;

public class LibraryManagementSystemImpl implements LibraryManagementSystem {

    private final DatabaseConnector connector;

    public LibraryManagementSystemImpl(DatabaseConnector connector) {
        this.connector = connector;
    }
    // public LibraryManagementSystemImpl(LibraryManagementSystemImpl sys){
    //     this.connector=sys.connector;
    // }

    @Override
    public ApiResult storeBook(Book book) {
        Connection conn=connector.getConn();
        try{
            PreparedStatement pStmt=conn.prepareStatement(
                "insert into book(category,title,press,publish_year,author,price,stock) values(?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            // pStmt.setInt(1, book.getBookId());
            pStmt.setString(1, book.getCategory());
            pStmt.setString(2, book.getTitle());
            pStmt.setString(3, book.getPress());
            pStmt.setInt(4, book.getPublishYear());
            pStmt.setString(5, book.getAuthor());
            pStmt.setDouble(6, book.getPrice());
            pStmt.setInt(7, book.getStock());
            pStmt.executeUpdate();
            ResultSet rset=pStmt.getGeneratedKeys();
            if(rset.next()) book.setBookId(rset.getInt(1));
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }

    @Override
    public ApiResult incBookStock(int bookId, int deltaStock) {
        Connection conn=connector.getConn();
        try{
            PreparedStatement pStmt=conn.prepareStatement("select * from `book` where book_id=?");
            pStmt.setInt(1, bookId);
            ResultSet rset=pStmt.executeQuery();
            if(!rset.next())return new ApiResult(false, "The book does not exist.");
            else if(rset.getInt(8)+deltaStock<0) return new ApiResult(false,"The stock can not be negative.");
            pStmt=conn.prepareStatement("update `book` set stock=stock+? where book_id=?");
            pStmt.setInt(1, deltaStock);
            pStmt.setInt(2, bookId);
            pStmt.executeUpdate();
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }

    @Override
    public ApiResult storeBook(List<Book> books) {
        Connection conn=connector.getConn();
        try{
            PreparedStatement pStmt2=conn.prepareStatement(
                "insert into `book`(category,title,press,publish_year,author,price,stock) values(?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            for(int i=0;i<books.size();i++)
            {
                Book book=books.get(i);
                pStmt2.setString(1, book.getCategory());
                pStmt2.setString(2, book.getTitle());
                pStmt2.setString(3, book.getPress());
                pStmt2.setInt(4, book.getPublishYear());
                pStmt2.setString(5, book.getAuthor());
                pStmt2.setDouble(6, book.getPrice());
                pStmt2.setInt(7, book.getStock());
                pStmt2.addBatch();
            }
            pStmt2.executeBatch();
            ResultSet rset=pStmt2.getGeneratedKeys();
            int i=0;
            while(rset.next()){
                books.get(i).setBookId(rset.getInt(1));
                i++;
            }
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }

    @Override
    public ApiResult removeBook(int bookId) {
        Connection conn=connector.getConn();
        try{
            PreparedStatement pStmt=conn.prepareStatement("select * from `borrow` where book_id=? and return_time=0");
            pStmt.setInt(1, bookId);
            if(pStmt.executeQuery().next()) return new ApiResult(false,"Someone has not returned this book.");
            pStmt=conn.prepareStatement("delete from `book` where book_id=?");
            pStmt.setInt(1, bookId);
            int n=pStmt.executeUpdate();
            if(n==0) throw new Exception("The book does not exist");
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }

    @Override
    public ApiResult modifyBookInfo(Book book) {
        Connection conn=connector.getConn();
        try{
            PreparedStatement pStmt=conn.prepareStatement("update `book` set category=?, title=?, press=?, publish_year=?, author=?, price=? where book_id=?");
            pStmt.setString(1, book.getCategory());
            pStmt.setString(2, book.getTitle());
            pStmt.setString(3, book.getPress());
            pStmt.setInt(4, book.getPublishYear());
            pStmt.setString(5, book.getAuthor());
            pStmt.setDouble(6, book.getPrice());
            pStmt.setInt(7, book.getBookId());
            if(pStmt.executeUpdate()==0) throw new Exception("The book does not exist.");
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }

    @Override
    public ApiResult queryBook(BookQueryConditions conditions) {
        Connection conn = connector.getConn();
        List<Book> books=new ArrayList<Book>();
        try{
            StringBuilder sql=new StringBuilder("select * from `book` where 1=1");
            List<Object> parameter = new ArrayList<>();
            if(conditions.getCategory()!=null){
                sql.append(" and category like ?");
                parameter.add("%"+conditions.getCategory()+"%");
            }
            if(conditions.getTitle()!=null){
                sql.append(" and title like ?");
                parameter.add("%"+conditions.getTitle()+"%");
            }
            if(conditions.getPress()!=null){
                sql.append(" and press like ?");
                parameter.add("%"+conditions.getPress()+"%");
            }
            if(conditions.getMinPublishYear()!=null){
                sql.append(" and publish_year>=?");
                parameter.add(conditions.getMinPublishYear());
            }
            if(conditions.getMaxPublishYear()!=null){
                sql.append(" and publish_year<=?");
                parameter.add(conditions.getMaxPublishYear());
            }
            if(conditions.getAuthor()!=null){
                sql.append(" and author like ?");
                parameter.add("%"+conditions.getAuthor()+"%");
            }
            if(conditions.getMinPrice()!=null){
                sql.append(" and price>=?");
                parameter.add(conditions.getMinPrice());
            }
            if(conditions.getMaxPrice()!=null){
                sql.append(" and price<=?");
                parameter.add(conditions.getMaxPrice());
            }
            sql.append(" order by ").append(conditions.getSortBy().getValue());
            sql.append(" ").append(conditions.getSortOrder().getValue());
            if(conditions.getSortBy().getValue()!="book_id"){
                sql.append(", book_id asc");
            }
            PreparedStatement pStmt = conn.prepareStatement(sql.toString());
            for(int i=0;i<parameter.size();i++)
                pStmt.setObject(i+1,parameter.get(i));
            ResultSet rset=pStmt.executeQuery();
            while(rset.next()){
                Book book=new Book(rset.getString(2),rset.getString(3),rset.getString(4),rset.getInt(5),rset.getString(6),rset.getDouble(7),rset.getInt(8));
                book.setBookId(rset.getInt(1));
                books.add(book);
            }
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true,new BookQueryResults(books));
    }

    @Override
    public ApiResult borrowBook(Borrow borrow) {
        Connection conn=connector.getConn();
        try{
            PreparedStatement pStmt=conn.prepareStatement("select * from `borrow` where card_id=? and book_id=? and return_time=0");
            pStmt.setInt(1, borrow.getCardId());
            pStmt.setInt(2, borrow.getBookId());
            ResultSet rset=pStmt.executeQuery();
            if(rset.next()) return new ApiResult(false, "the user has borrowed the book and not returned it.");
            pStmt=conn.prepareStatement("insert into `borrow` values(?,?,?,0);");
            pStmt.setInt(1, borrow.getCardId());
            pStmt.setInt(2, borrow.getBookId());
            pStmt.setLong(3, borrow.getBorrowTime());
            pStmt.executeUpdate();
            pStmt=conn.prepareStatement("select * from `book` where book_id=? for update");
            pStmt.setInt(1, borrow.getBookId());
            rset=pStmt.executeQuery();
            if(rset.next()){
                if(rset.getInt(8)>0){
                    pStmt=conn.prepareStatement("update `book` set stock=stock-1 where book_id=?");
                    pStmt.setInt(1, borrow.getBookId());
                    pStmt.executeUpdate();
                }
                else throw new Exception("The stock is zero.");
            }
            else throw new Exception();
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }

    @Override
    public ApiResult returnBook(Borrow borrow) {
        Connection conn=connector.getConn();
        try{
            PreparedStatement pStmt=conn.prepareStatement("update borrow set return_time=? where book_id=? and card_id=? and return_time=0 and borrow_time<?");
            pStmt.setLong(1, borrow.getReturnTime());
            pStmt.setInt(2, borrow.getBookId());
            pStmt.setInt(3, borrow.getCardId());
            pStmt.setLong(4, borrow.getReturnTime());
            int n=pStmt.executeUpdate();
            if(n==0) throw new Exception("Book return failed.");
            this.incBookStock(borrow.getBookId(),1);
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }
    
    @Override
    public ApiResult showBorrowHistory(int cardId) {
        Connection conn =connector.getConn();
        List<Item> list = new ArrayList<Item>();
        try{
            PreparedStatement pStmt = conn.prepareStatement("select * from `borrow` where card_id=? order by borrow_time desc,book_id asc");
            PreparedStatement pStmt2= conn.prepareStatement("select * from `book` where book_id=?");
            pStmt.setInt(1, cardId);
            ResultSet rset=pStmt.executeQuery();
            while(rset.next()){
                Borrow borrow = new Borrow(rset.getInt(2),rset.getInt(1));
                borrow.setBorrowTime(rset.getLong(3));
                borrow.setReturnTime(rset.getLong(4));
                pStmt2.setInt(1, borrow.getBookId());
                ResultSet rset2=pStmt2.executeQuery();
                rset2.next();
                Book book=new Book(rset2.getString(2),rset2.getString(3),rset2.getString(4),rset2.getInt(5),rset2.getString(6),rset2.getDouble(7),rset2.getInt(8));
                book.setBookId(rset2.getInt(1));
                Item it=new Item(borrow.getCardId(),book,borrow);
                list.add(it);
            }
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false,e.getMessage());
        }
        return new ApiResult(true, new BorrowHistories(list));
    }

    @Override
    public ApiResult registerCard(Card card) {
        Connection conn = connector.getConn();
        try{
            PreparedStatement pStmt=conn.prepareStatement(
                "insert into `card`(name,department,type) values(?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            pStmt.setString(1, card.getName());
            pStmt.setString(2, card.getDepartment());
            pStmt.setString(3, card.getType().getStr());
            pStmt.executeUpdate();
            ResultSet rset=pStmt.getGeneratedKeys();
            if(rset.next()) card.setCardId(rset.getInt(1));
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());    
        }
        return new ApiResult(true, null);
    }

    @Override
    public ApiResult removeCard(int cardId) {
        Connection conn = connector.getConn();
        try{
            PreparedStatement pStmt=conn.prepareStatement(
                "select * from `borrow` where card_id = ? and return_time = 0");
            pStmt.setInt(1, cardId);
            ResultSet rset=pStmt.executeQuery();
            if(rset.next()) return new ApiResult(false,"there exists un-returned book under this user");
            pStmt=conn.prepareStatement("delete from `card` where card_id = ?");
            pStmt.setInt(1, cardId);
            int n=pStmt.executeUpdate();
            if(n==0) throw new Exception("The card_id does not exist");
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }

    @Override
    public ApiResult showCards() {
        Connection conn =connector.getConn();
        List<Card> list=new ArrayList<Card>();
        try{
            Statement stmt = conn.createStatement();
            ResultSet rset=stmt.executeQuery("select * from `card` order by card_id asc;");
            while(rset.next()){
                Card c=new Card(rset.getInt(1),
                                rset.getString(2),
                                rset.getString(3),
                                Card.CardType.values(rset.getString(4)));
                list.add(c);
            }
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false,e.getMessage());
        }
        return new ApiResult(true,new CardList(list));
    }

    @Override
    public ApiResult resetDatabase() {
        Connection conn = connector.getConn();
        try {
            Statement stmt = conn.createStatement();
            DBInitializer initializer = connector.getConf().getType().getDbInitializer();
            stmt.addBatch(initializer.sqlDropBorrow());
            stmt.addBatch(initializer.sqlDropBook());
            stmt.addBatch(initializer.sqlDropCard());
            stmt.addBatch(initializer.sqlCreateCard());
            stmt.addBatch(initializer.sqlCreateBook());
            stmt.addBatch(initializer.sqlCreateBorrow());
            stmt.executeBatch();
            commit(conn);
        } catch (Exception e) {
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true, null);
    }

    public ApiResult queryBook(int bookId){
        Connection conn=connector.getConn();
        Book book=null;
        try{
            PreparedStatement pStmt=conn.prepareStatement("select * from book where book_id=?");
            pStmt.setInt(1, bookId);
            ResultSet rset=pStmt.executeQuery();
            if(rset.next()){
                book=new Book(rset.getString(2),rset.getString(3),rset.getString(4),rset.getInt(5),rset.getString(6),rset.getDouble(7),rset.getInt(8));
                book.setBookId(rset.getInt(1));
            }
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true,book);
    }

    public ApiResult queryCard(int cardId){
        Connection conn=connector.getConn();
        Card card=null;
        try{
            PreparedStatement pStmt=conn.prepareStatement("select * from card where card_id=?");
            pStmt.setInt(1, cardId);
            ResultSet rset=pStmt.executeQuery();
            if(rset.next()){
                card=new Card(rset.getInt(1),rset.getString(2),rset.getString(3),Card.CardType.values(rset.getString(4)));
            }
            commit(conn);
        }catch(Exception e){
            rollback(conn);
            return new ApiResult(false, e.getMessage());
        }
        return new ApiResult(true,card);
    }
    
    private void rollback(Connection conn) {
        try {
            conn.rollback();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void commit(Connection conn) {
        try {
            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
