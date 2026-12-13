package bean.eredua;

import java.io.File;
import java.io.Serializable;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;

import businessLogic.BLFacade;
import domain.Sale;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("eskaintzakKontsultatuBean")
@SessionScoped
public class EskaintzakKontsultatuBean implements Serializable {
	private static final long serialVersionUID = 1L;
	private String bilaketa = "";
	private List<Sale> eskaintzak;

	public EskaintzakKontsultatuBean() {}

	public String getBilaketa() {
		return this.bilaketa;
	}
	public void setBilaketa(String bilaketa) {
		this.bilaketa = bilaketa;
	}
	public List<Sale> getEskaintzak() {
		return this.eskaintzak;
	}
	public void setEskaintzak(List<Sale> eskaintza) {
		this.eskaintzak = eskaintza;
	}

	public String bilatu() {
		try {
			BLFacade facade = FacadeBean.getBusinessLogic();
			if (bilaketa == null) {
				bilaketa = "";
			}
			eskaintzak = facade.getSales(bilaketa);
		} catch (Exception e) {
			e.printStackTrace();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea", "Ezin dira eskaintzak kargatu: " + e.getMessage()));
		}
		return null;
	}

	public String getIrudiaBase64(String fileName) {
		if (fileName == null || fileName.isEmpty()) {
			return "";
		}
		try {
			File imgFile = new File("src/main/resources/images/" + fileName);
			if (!imgFile.exists()) {
				return "";
			}
			byte[] bytes = Files.readAllBytes(imgFile.toPath());
			return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
		} catch (Exception e) {
			e.printStackTrace();
			return "";
		}
	}
}