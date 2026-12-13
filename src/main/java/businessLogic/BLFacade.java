package businessLogic;

import java.awt.Image;
import java.io.File;
import java.util.Date;
import java.util.List;

import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public interface BLFacade {

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException;

	public List<Sale> getSales(String desc);

	public List<Sale> getPublishedSales(String desc, Date pubDate);

	public void initializeBD();

	public Image downloadImage(String imageName);
	
	public Seller login(String email, String password);

	public Seller register(String email, String name, String password);
	
	public List<Sale> getSalesByStatus(int status);
}