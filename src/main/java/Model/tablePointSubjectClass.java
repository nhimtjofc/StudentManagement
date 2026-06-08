package Model;

public class tablePointSubjectClass {
	private String maHS;
	private String maMH;
	private String maHK;
	private String tenHS;
	private float mieng;
	private float muoiLamPhut;
	private float motTiet;
	private float hocKy;
	private float tbMon;

	// Constructor cũ (backward compatible)
	public tablePointSubjectClass(String tenHS, float mieng, float muoiLamPhut, float motTiet, float hocKy,
			float tbMon) {
		this.tenHS = tenHS;
		this.mieng = mieng;
		this.muoiLamPhut = muoiLamPhut;
		this.motTiet = motTiet;
		this.hocKy = hocKy;
		this.tbMon = tbMon;
	}

	// Constructor mới (với IDs)
	public tablePointSubjectClass(String maHS, String maMH, String maHK, String tenHS, float mieng,
			float muoiLamPhut, float motTiet, float hocKy, float tbMon) {
		this.maHS = maHS;
		this.maMH = maMH;
		this.maHK = maHK;
		this.tenHS = tenHS;
		this.mieng = mieng;
		this.muoiLamPhut = muoiLamPhut;
		this.motTiet = motTiet;
		this.hocKy = hocKy;
		this.tbMon = tbMon;
	}

	public String getMaHS() {
		return maHS;
	}

	public void setMaHS(String maHS) {
		this.maHS = maHS;
	}

	public String getMaMH() {
		return maMH;
	}

	public void setMaMH(String maMH) {
		this.maMH = maMH;
	}

	public String getMaHK() {
		return maHK;
	}

	public void setMaHK(String maHK) {
		this.maHK = maHK;
	}

	public String getTenHS() {
		return tenHS;
	}

	public void setTenHS(String tenHS) {
		this.tenHS = tenHS;
	}

	public float getMieng() {
		return mieng;
	}

	public void setMieng(float mieng) {
		this.mieng = mieng;
	}

	public float getMuoiLamPhut() {
		return muoiLamPhut;
	}

	public void setMuoiLamPhut(float muoiLamPhut) {
		this.muoiLamPhut = muoiLamPhut;
	}

	public float getMotTiet() {
		return motTiet;
	}

	public void setMotTiet(float motTiet) {
		this.motTiet = motTiet;
	}

	public float getHocKy() {
		return hocKy;
	}

	public void setHocKy(float hocKy) {
		this.hocKy = hocKy;
	}

	public float getTbMon() {
		return tbMon;
	}

	public void setTbMon(float tbMon) {
		this.tbMon = tbMon;
	}
}