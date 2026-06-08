package Dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import Model.Lop;
import Model.TraCuuKhoi;

public class infoClassDao {

	private DataSource datasource;

	public infoClassDao(DataSource datasource) {
		this.datasource = datasource;
	}

	public List<Lop> selectAllClass() throws ClassNotFoundException {
		List<Lop> DSL = new ArrayList<>();
		try (Connection connection = datasource.getConnection();
				Statement statement = connection.createStatement();
				ResultSet rs = statement.executeQuery("select * from Lop")) {
			while (rs.next()) {
				String maLop = rs.getString(1);
				String tenLop = rs.getString(2);
				int siSo = rs.getInt(3);
				String maKhoi = rs.getString(4);
				String maNH = rs.getString(5);

				Lop l = new Lop(maLop, tenLop, siSo, maKhoi, maNH);
				DSL.add(l);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return DSL;
	}
	
	public Lop selectOneClass(String maHS) throws ClassNotFoundException {
		String sql = "select l.malop, l.tenlop, l.siso, l.makhoi, l.manh from hocsinh hs, quatrinh qt, lop l where hs.mahs = qt.mahs and l.malop=qt.malop and hs.mahs=?;";
		try (Connection connection = datasource.getConnection();
		         PreparedStatement statement = connection.prepareStatement(sql)){
				statement.setString(1, maHS);
				ResultSet rs = statement.executeQuery();
				while(rs.next()) {
					return new Lop(rs.getString(1),rs.getString(2),rs.getInt(3),rs.getString(4),rs.getString(5));
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		return null;
	}

	public boolean insertClass(Lop l) throws ClassNotFoundException {
		// Kiểm tra trùng tên lớp trực tiếp trước khi thêm
		String checkQuery = "SELECT COUNT(*) FROM Lop WHERE LOWER(TenLop) = LOWER(?)";
		String querySelectId = "SELECT MaLop FROM Lop order by length(MaLop), MaLop";
		String INSERT_CLASS = "INSERT INTO Lop VALUES (?,?,?,?,?)";
		String maKhoi = idKhoi(l.getTenLop());
		String maNH = "NH1";
		
		try (Connection connection = datasource.getConnection();
			 PreparedStatement checkStmt = connection.prepareStatement(checkQuery)) {
			
			checkStmt.setString(1, l.getTenLop().trim());
			try (ResultSet rsCheck = checkStmt.executeQuery()) {
				if (rsCheck.next() && rsCheck.getInt(1) > 0) {
					return false; // Trùng tên lớp thật thì thoát luôn
				}
			}

			try (Statement stmt = connection.createStatement();
				 PreparedStatement statement = connection.prepareStatement(INSERT_CLASS);
				 ResultSet rs = stmt.executeQuery(querySelectId)) {
				
				String currentClassId = "";
				String nextClassId = "";
				String prefixClassId = "L";
				int max = 0;
				
				while (rs.next()) {
					currentClassId = rs.getString(1);
					if (currentClassId != null && currentClassId.startsWith(prefixClassId)) {
						try {
							int num = Integer.parseInt(currentClassId.substring(1));
							if (num > max) {
								max = num;
							}
						} catch (NumberFormatException e) {
							// Bỏ qua nếu mã không đúng định dạng tăng tự động
						}
					}
				}
				nextClassId = prefixClassId + (max + 1);

				statement.setString(1, nextClassId);
				statement.setString(2, l.getTenLop().trim());
				statement.setInt(3, l.getSiSo());
				statement.setString(4, maKhoi);
				statement.setString(5, maNH);

				int rowAffected = statement.executeUpdate();
				return rowAffected > 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	private String idKhoi(String tenLop) {
		if (tenLop != null) {
			tenLop = tenLop.trim();
			if (tenLop.startsWith("10")) return "K10";
			if (tenLop.startsWith("11")) return "K11";
			if (tenLop.startsWith("12")) return "K12";
		}
		return "K10"; // Mặc định nếu không tìm thấy
	}

	public List<TraCuuKhoi> selectKhoi(String nameKhoi) throws ClassNotFoundException, SQLException {
		List<TraCuuKhoi> listNameKhoi = new ArrayList<>();
		String SELECT_KHOI = "SELECT l.TenLop, l.siSo FROM KHOI k, LOP l WHERE k.TenKhoi = ? AND l.MaKhoi = k.MaKhoi;";
		try (Connection connection = datasource.getConnection();
				PreparedStatement preparedStatement = connection.prepareStatement(SELECT_KHOI)) {
			preparedStatement.setString(1, nameKhoi);
			try (ResultSet rs = preparedStatement.executeQuery()) {
				while (rs.next()) {
					String tenLop = rs.getString(1);
					int siSo = rs.getInt(2);
					TraCuuKhoi tck = new TraCuuKhoi(tenLop, siSo);
					listNameKhoi.add(tck);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return listNameKhoi;
	}
	public boolean updateClass(Lop nameClass, String nameClassOld) throws ClassNotFoundException {
	    // SỬA TẠI ĐÂY: Bổ sung thêm "SiSo = ?" vào câu lệnh SQL để Java cập nhật sĩ số vào DB
	    String UPDATE_CLASS = "UPDATE lop SET TenLop = ?, SiSo = ? WHERE TenLop = ?";
	    try (Connection connection = datasource.getConnection();
	            PreparedStatement statement = connection.prepareStatement(UPDATE_CLASS)) {
	        
	        statement.setString(1, nameClass.getTenLop());
	        statement.setInt(2, nameClass.getSiSo()); // Nạp sĩ số mới từ giao diện vào vị trí dấu hỏi số 2
	        statement.setString(3, nameClassOld.trim()); // Điều kiện lọc theo tên lớp cũ ở vị trí dấu hỏi số 3
	        
	        int rowsAffected = statement.executeUpdate();
	        return rowsAffected > 0;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false;
	}

	public boolean deleteClass(String nameClass) throws ClassNotFoundException {
	    String SELECT_CLASS = "SELECT MaLop FROM LOP WHERE TenLop = ?";
	    String COUNT_STUDENTS = "SELECT COUNT(*) FROM QUATRINH WHERE MaLop = ?";
	    String DELETE_CLASS = "DELETE FROM LOP WHERE MaLop = ?";

	    try (Connection connection = datasource.getConnection();
	         PreparedStatement selectStmt = connection.prepareStatement(SELECT_CLASS);
	         PreparedStatement countStmt = connection.prepareStatement(COUNT_STUDENTS);
	         PreparedStatement deleteStmt = connection.prepareStatement(DELETE_CLASS)) {

	        selectStmt.setString(1, nameClass.trim());
	        try (ResultSet rs = selectStmt.executeQuery()) {
		        if (rs.next()) {
		            String currentClassId = rs.getString(1);
		            countStmt.setString(1, currentClassId);
		            try (ResultSet countRs = countStmt.executeQuery()) {
			            if (countRs.next() && countRs.getInt(1) < 1) {
			                deleteStmt.setString(1, currentClassId);
			                int rowsAffected = deleteStmt.executeUpdate();
			                return rowsAffected > 0;
			            }
		            }
		        }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false;
	}
}