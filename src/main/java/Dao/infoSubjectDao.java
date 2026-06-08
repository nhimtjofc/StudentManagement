package Dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import Model.LoaiHinhKiemTra;
import Model.Mon;

public class infoSubjectDao {
	private DataSource datasource;
		
	public infoSubjectDao(DataSource datasource) {
		this.datasource = datasource;
	}
		
	public List<Mon> selectAllSubject() throws ClassNotFoundException {
		List<Mon> DSM = new ArrayList<>();
		try	(Connection connection = datasource.getConnection();
			Statement statement = connection.createStatement();	
			ResultSet rs = statement.executeQuery("select * from Mon")) {
			while (rs.next()) {
				String id = rs.getString(1);
				String tenMH = rs.getString(2);
				int heSo = rs.getInt(3);

				Mon m = new Mon(id, tenMH, heSo);
				DSM.add(m);
			} 
		}catch (SQLException e) {
            e.printStackTrace();
        }
		return DSM;
	}
	
	public List<LoaiHinhKiemTra> selectLHKT() throws ClassNotFoundException {
		List<LoaiHinhKiemTra> DSLHKT = new ArrayList<>();
		try	(Connection connection = datasource.getConnection();
			Statement statement = connection.createStatement();	
			ResultSet rs = statement.executeQuery("select * from loaihinhkiemtra")) {
			while (rs.next()) {
				String id = rs.getString(1);
				String tenLHKT = rs.getString(2);
				int heSo = rs.getInt(3);

				LoaiHinhKiemTra m = new LoaiHinhKiemTra(id, tenLHKT, heSo);
				DSLHKT.add(m);
			} 
		}catch (SQLException e) {
            e.printStackTrace();
        }
		return DSLHKT;
	}
	
	public boolean insertMon(Mon m) throws ClassNotFoundException {
		String checkQuery = "SELECT COUNT(*) FROM Mon WHERE LOWER(TenMH) = LOWER(?)";
		String querySelectId = "SELECT MaMH FROM Mon order by length(MaMH), MaMH";
		String INSERT_SUBJECT = "INSERT INTO Mon VALUES (?,?,?)";
		
		try (Connection connection = datasource.getConnection();
			 PreparedStatement checkStmt = connection.prepareStatement(checkQuery)) {
			
			checkStmt.setString(1, m.getTenMH().trim());
			try (ResultSet rsCheck = checkStmt.executeQuery()) {
				if (rsCheck.next() && rsCheck.getInt(1) > 0) {
					return false; // Trùng tên môn học
				}
			}

			try (Statement stmt = connection.createStatement();
				 PreparedStatement statement = connection.prepareStatement(INSERT_SUBJECT);
				 ResultSet rs = stmt.executeQuery(querySelectId)) {
				
				String currentSubjectId = "";
				String nextSubjectId = "";
				String prefixSubjectId = "MH";
				int max = 0;
				
				while (rs.next()) {
					currentSubjectId = rs.getString(1);
					if (currentSubjectId != null && currentSubjectId.startsWith(prefixSubjectId)) {
						try {
							int num = Integer.parseInt(currentSubjectId.substring(2));
							if (num > max) {
								max = num;
							}
						} catch (NumberFormatException e) {
							// Bỏ qua các mã dạng chữ như TOAN, VAN, ANH
						}
					}
				}
				nextSubjectId = prefixSubjectId + (max + 1);
					
				statement.setString(1, nextSubjectId);
				statement.setString(2, m.getTenMH().trim());
				statement.setInt(3, m.getHeSo());
					
				int rowAffected = statement.executeUpdate();
				return rowAffected > 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public boolean updateSubject(Mon mon, String nameSubjectOld) throws ClassNotFoundException {
		String UPDATE_SUBJECT = "update mon set TenMH = ?, HeSo = ? where TenMH = ?";
		try (Connection connection = datasource.getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_SUBJECT)) {
			statement.setString(1, mon.getTenMH());
			statement.setInt(2, mon.getHeSo());	
			statement.setString(3, nameSubjectOld.trim());	
			int rowsAffected = statement.executeUpdate();
			return rowsAffected > 0;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public boolean deleteSubject(String nameSubject) throws ClassNotFoundException {
		String DELETE_SUBJECT = "delete from mon where TenMH = ?";
		try (Connection connection = datasource.getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SUBJECT)) {
			statement.setString(1, nameSubject.trim());
			int rowsAffected = statement.executeUpdate();
			return rowsAffected > 0;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
}