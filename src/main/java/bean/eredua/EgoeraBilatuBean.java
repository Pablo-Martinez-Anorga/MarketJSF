package bean.eredua;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import javax.imageio.ImageIO;

import org.primefaces.event.SelectEvent;

import businessLogic.BLFacade;
import domain.Sale;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("egoeraBilatuBean")
@SessionScoped
public class EgoeraBilatuBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private int aukeratutakoEgoera = 1;
	private List<erabiltzaileEgoera> egoerak;
	private List<Sale> eskaintzak;
	private Sale aukeratutakoEskaintza;

	public EgoeraBilatuBean() {
		egoerak = new ArrayList<erabiltzaileEgoera>();
		egoerak.add(new erabiltzaileEgoera("OSO ONA", 1));
		egoerak.add(new erabiltzaileEgoera("ONA", 2));
		egoerak.add(new erabiltzaileEgoera("NAHIKOA", 3));
		egoerak.add(new erabiltzaileEgoera("TXARRA", 4));
		egoerak.add(new erabiltzaileEgoera("OSO TXARRA", 5));
		eskaintzak = new ArrayList<Sale>();
	}

	public int getAukeratutakoEgoera() {
		return aukeratutakoEgoera;
	}

	public void setAukeratutakoEgoera(int aukeratutakoEgoera) {
		this.aukeratutakoEgoera = aukeratutakoEgoera;
	}

	public List<erabiltzaileEgoera> getEgoerak() {
		return egoerak;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}

	public void setEskaintzak(List<Sale> eskaintzak) {
		this.eskaintzak = eskaintzak;
	}

	public Sale getAukeratutakoEskaintza() {
		return aukeratutakoEskaintza;
	}

	public void setAukeratutakoEskaintza(Sale aukeratutakoEskaintza) {
		this.aukeratutakoEskaintza = aukeratutakoEskaintza;
	}

	public String bilatu() {
		this.aukeratutakoEskaintza = null;
		BLFacade facade = FacadeBean.getBusinessLogic();
		this.eskaintzak = facade.getSalesByStatus(aukeratutakoEgoera);
		return null;
	}

	public void onRowSelect(SelectEvent<Sale> event) {
		this.aukeratutakoEskaintza = event.getObject();
		FacesContext fc = FacesContext.getCurrentInstance();
		fc.getApplication().getNavigationHandler().handleNavigation(fc, null, "xehetasunak");
	}

	public String atzera() {
		this.aukeratutakoEskaintza = null;
		return "atzera";
	}

	public String getEgoeraIzena(int status) {
		for (erabiltzaileEgoera e : egoerak) {
			if (e.getBalioa() == status) {
				return e.getMota();
			}
		}
		return String.valueOf(status);
	}

	public String getIrudiaBase64(String fileName) {
		if (fileName == null || fileName.isEmpty()) {
			return "";
		}
		try {
			Image img = FacadeBean.getBusinessLogic().downloadImage(fileName);
			if (img instanceof BufferedImage) {
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				ImageIO.write((BufferedImage) img, "png", baos);
				String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
				return "data:image/png;base64," + base64;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}
}