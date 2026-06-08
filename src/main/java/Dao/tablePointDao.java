package Dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import Model.HocSinh;
import Model.QuaTrinh;
import Model.tablePointSubjectClass;

public class tablePointDao {
	private DataSource datasource;
	
	public tablePointDao(DataSource datasource) {
		this.datasource = datasource;
	}
	
	public List<tablePointSubjectClass> selectPoint (String nameClass, int hocKy, String nameSubject) throws ClassNotFoundException, SQLException {
		List<tablePointSubjectClass> listPointStudent = new ArrayList<>();
		String SELECT_TABLE_POINT = "SELECT DISTINCT HS.MaHS, BANGDIEM.MaMH, HK.MaHK, HS.TenHS,\r\n"
								+ "    MAX(CASE WHEN LHKT.TenLHKT = 'Miệng' THEN CTLHKT.Diem ELSE 0 END) AS DiemMieng,\r\n"
								+ "    MAX(CASE WHEN LHKT.TenLHKT = '15 phút' THEN CTLHKT.Diem ELSE 0 END) AS Diem15Phut,\r\n"
								+ "    MAX(CASE WHEN LHKT.TenLHKT = '1 tiết' THEN CTLHKT.Diem ELSE 0 END) AS Diem1Tiet,\r\n"
								+ "    MAX(CASE WHEN LHKT.TenLHKT = 'Học kỳ' THEN CTLHKT.Diem ELSE 0 END) AS DiemHocKy,\r\n"
								+ "    COALESCE(CTBANGDIEMHS.DiemTBMon, 0) AS DiemTBMon\r\n"
								+ "FROM \r\n"
								+ "    HOCSINH HS\r\n"
								+ "    INNER JOIN CT_BANGDIEMMON_HS CTBANGDIEMHS ON HS.MaHS = CTBANGDIEMHS.MaHS\r\n"
								+ "    INNER JOIN BANGDIEMMON BANGDIEM ON CTBANGDIEMHS.MaBangDiemMon = BANGDIEM.MaBangDiemMon\r\n"
								+ "    INNER JOIN LOP L ON L.MaLop = BANGDIEM.MaLop\r\n"
								+ "    INNER JOIN HOCKY HK ON HK.MaHK = BANGDIEM.MaHK\r\n"
								+ "    INNER JOIN MON M ON M.MAMH = BANGDIEM.MAMH\r\n"
								+ "    INNER JOIN CT_BANGDIEMMON_LHKT CTLHKT ON CTBANGDIEMHS.MaCT_BangDiemMon = CTLHKT.MaCT_BangDiemMon\r\n"
								+ "    INNER JOIN LOAIHINHKIEMTRA LHKT ON CTLHKT.MaLHKT = LHKT.MaLHKT\r\n"
								+ "WHERE L.TenLop = ? AND HK.TenHK = ? AND M.TenMH = ?\r\n"
								+ "GROUP BY \r\n"
								+ "    HS.MaHS, BANGDIEM.MaMH, HK.MaHK, HS.TenHS, CTBANGDIEMHS.DiemTBMon\r\n"
								+ "ORDER BY \r\n"
								+ "    HS.TenHS;";
		try (Connection connection = datasource.getConnection();
				Statement stmt = connection.createStatement();
				PreparedStatement preparedStatement = connection.prepareStatement(SELECT_TABLE_POINT);){
			preparedStatement.setString(1, nameClass);
			preparedStatement.setInt(2, hocKy);
			preparedStatement.setString(3, nameSubject);
			ResultSet rs = preparedStatement.executeQuery();
			while (rs.next()) {
				String maHS = rs.getString(1);
				String maMH = rs.getString(2);
				String maHK = rs.getString(3);
				String tenHS = rs.getString(4);
				float diemMieng = rs.getFloat(5);
				float diem15phut = rs.getFloat(6);
				float diem1tiet = rs.getFloat(7);
				float diemHK = rs.getFloat(8);
				float diemTB = rs.getFloat(9);
				tablePointSubjectClass diem = new tablePointSubjectClass(maHS, maMH, maHK, tenHS, diemMieng, diem15phut, diem1tiet, diemHK, diemTB);
				listPointStudent.add(diem);
			}
		}	catch (SQLException e) {
			e.printStackTrace();
		}
		return listPointStudent;
	}
	
	public List<tablePointSubjectClass> selectPointOneStudent(String maHS) throws ClassNotFoundException {
		List<tablePointSubjectClass> listPointOneStudent = new ArrayList<>();
		String sql = "SELECT distinct M.tenmh,\r\n"
				+ "	MAX(CASE WHEN LHKT.TenLHKT = 'Miệng' THEN CTLHKT.Diem END) AS DiemMieng,\r\n"
				+ "	MAX(CASE WHEN LHKT.TenLHKT = '15 phút' THEN CTLHKT.Diem END) AS Diem15Phut,\r\n"
				+ "	MAX(CASE WHEN LHKT.TenLHKT = '1 tiết' THEN CTLHKT.Diem END) AS Diem1Tiet,\r\n"
				+ "	MAX(CASE WHEN LHKT.TenLHKT = 'Học kỳ' THEN CTLHKT.Diem END) AS DiemHocKy,\r\n"
				+ "	MAX(CASE WHEN CTBANGDIEMHS.DiemTBMon IS NOT NULL THEN CTBANGDIEMHS.DiemTBMon END) AS DiemTBMon"
				+ " FROM HOCSINH HS\r\n"
				+ "	INNER JOIN CT_BANGDIEMMON_HS CTBANGDIEMHS ON HS.MaHS = CTBANGDIEMHS.MaHS\r\n"
				+ "	INNER JOIN BANGDIEMMON BANGDIEM ON CTBANGDIEMHS.MaBangDiemMon = BANGDIEM.MaBangDiemMon\r\n"
				+ "	INNER JOIN LOP L ON L.MaLop = BANGDIEM.MaLop\r\n"
				+ "	INNER JOIN HOCKY HK ON HK.MaHK = BANGDIEM.MaHK\r\n"
				+ "	INNER JOIN MON M ON M.MAMH = BANGDIEM.MAMH\r\n"
				+ "	INNER JOIN CT_BANGDIEMMON_LHKT CTLHKT ON CTBANGDIEMHS.MaCT_BangDiemMon = CTLHKT.MaCT_BangDiemMon\r\n"
				+ "	INNER JOIN LOAIHINHKIEMTRA LHKT ON CTLHKT.MaLHKT = LHKT.MaLHKT\r\n"
				+ "WHERE HS.mahs = ?\r\n"
				+ "GROUP BY \r\n"
				+ "M.tenmh, HK.mahk\r\n"
				+ "ORDER BY \r\n"
				+ "M.tenmh";
		try (Connection connection = datasource.getConnection();
				Statement stmt = connection.createStatement();
		         PreparedStatement statement = connection.prepareStatement(sql)){
				statement.setString(1, maHS);
				ResultSet rs = statement.executeQuery();
				while(rs.next()) {
					tablePointSubjectClass pOneStudent = new tablePointSubjectClass(rs.getString(1),rs.getFloat(2),rs.getFloat(3),rs.getFloat(4),rs.getFloat(5),rs.getFloat(6));
					listPointOneStudent.add(pOneStudent);
				}
			} catch (Exception e) {
			}
		return listPointOneStudent;
	}
	
	public QuaTrinh selectAVGStudent(String maHS) throws ClassNotFoundException {
		String sql = "SELECT * FROM quatrinh WHERE mahs = ? LIMIT 1;";
		try (Connection connection = datasource.getConnection();
		         PreparedStatement statement = connection.prepareStatement(sql)){
				statement.setString(1, maHS);
				ResultSet rs = statement.executeQuery();
				while(rs.next()) {
					return new QuaTrinh(rs.getString(1),rs.getString(2),rs.getString(3),rs.getFloat(4));
				}
			} catch (Exception e) {
			}
		return null;
	}
	
	public boolean InputPoint(String maHS, String maMH, String maHK, float diem, String maLHKT) 
	        throws ClassNotFoundException {
	    String sql = "UPDATE CT_BANGDIEMMON_LHKT SET Diem = ? WHERE MaCT_BangDiemMon = ? AND MaLHKT = ?;";
	    boolean isvalid = false;
	    
	    try (Connection connection = datasource.getConnection();
	         PreparedStatement statement = connection.prepareStatement(sql)){
	        
	        statement.setFloat(1, diem);
	        statement.setString(2, "CT-" + maHS + "-" + maMH + "-" + maHK);
	        statement.setString(3, maLHKT);
	        
	        int rowAffected = statement.executeUpdate();
	        
	        if (rowAffected > 0) {
	            isvalid = true;
	            System.out.println("✅ Điểm được lưu thành công!");
	            
	            // Gọi procedure tính điểm TB môn
	            try (Statement callStatement = connection.createStatement()) {
	                String maCT = "CT-" + maHS + "-" + maMH + "-" + maHK;
	                String callProc = "CALL PROC_AVG_MON('" + maCT + "', @DiemTBMon);";
	                callStatement.execute(callProc);
	                System.out.println("✅ Procedure PROC_AVG_MON được thực thi!");
	            } catch (SQLException procException) {
	                System.err.println("⚠️ Lỗi khi gọi procedure: " + procException.getMessage());
	                // Không làm fail toàn bộ operation
	            }
	        } else {
	            isvalid = false;
	            System.err.println("❌ Không tìm thấy record để update!");
	            throw new SQLException("Không tìm thấy MaCT_BangDiemMon: " + "CT-" + maHS + "-" + maMH + "-" + maHK);
	        }
	        
	    } catch (SQLException e) {
	        System.err.println("❌ Lỗi SQL: " + e.getMessage());
	        System.err.println("❌ Error Code: " + e.getErrorCode());
	        System.err.println("❌ SQLState: " + e.getSQLState());
	        e.printStackTrace();
	        isvalid = false;
	    }
	    
	    return isvalid;
	}
}
