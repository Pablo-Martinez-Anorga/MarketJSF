package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import configuration.UtilDate;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class HibernateDataAccess {

	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public HibernateDataAccess() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			Long count = em.createQuery("SELECT COUNT(s) FROM Seller s", Long.class).getSingleResult();
			if (count == 0) {
				em.close();
				initializeDB();
				return;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
	}

	public void initializeDB() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez", "123");
			Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga", "123");
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller", "123");

			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 20, 2, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);

			em.getTransaction().commit();
			System.out.println("Db initialized");
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
		} finally {
			em.close();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		System.out.println(">> HibernateDataAccess: createSale => title=" + title + " seller=" + sellerEmail);

		if (title == null || description == null || pubDate == null || sellerEmail == null) {
			throw new ParamNullException("Eremu guztiak bete behar dira.");
		}
		if (pubDate.before(UtilDate.trim(new Date()))) {
			throw new MustBeLaterThanTodayException("Argitaratze data ezin da gaurkoa baino lehenagokoa izan.");
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Seller seller = em.find(Seller.class, sellerEmail);
			if (seller == null) {
				em.getTransaction().rollback();
				return null;
			}
			if (seller.doesSaleExists(title)) {
				em.getTransaction().rollback();
				throw new SaleAlreadyExistException("Eskaintza hau jada existitzen da.");
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			em.persist(sale);

			em.getTransaction().commit();
			System.out.println("Sale stored: " + sale + " " + seller);
			return sale;
		} catch (SaleAlreadyExistException e) {
			throw e;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		} finally {
			em.close();
		}
	}

	public List<Sale> getSales(String desc) {
		System.out.println(">> HibernateDataAccess: getSales => desc=" + desc);
		String search = (desc == null) ? "" : desc;

		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc", Sale.class);
			query.setParameter("desc", "%" + search + "%");
			return new ArrayList<Sale>(query.getResultList());
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<Sale>();
		} finally {
			em.close();
		}
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> HibernateDataAccess: getPublishedSales => desc=" + desc);
		String search = (desc == null) ? "" : desc;

		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :pubDate", Sale.class);
			query.setParameter("desc", "%" + search + "%");
			query.setParameter("pubDate", pubDate);
			return new ArrayList<Sale>(query.getResultList());
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<Sale>();
		} finally {
			em.close();
		}
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {
			ex.printStackTrace();
		}
		return targetImg;
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}
	
	public Seller login(String email, String password) {
		if (email == null || password == null) {
			return null;
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			Seller seller = em.find(Seller.class, email.trim());
			if (seller != null && password.equals(seller.getPassword())) {
				return seller;
			}
			return null;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			em.close();
		}
	}

	public Seller register(String email, String name, String password) {
		if (email == null || email.trim().isEmpty() || name == null || name.trim().isEmpty()
				|| password == null || password.isEmpty()) {
			return null;
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			String cleanEmail = email.trim();
			if (em.find(Seller.class, cleanEmail) != null) {
				em.getTransaction().rollback();
				return null;
			}
			Seller newSeller = new Seller(cleanEmail, name.trim(), password);
			em.persist(newSeller);
			em.getTransaction().commit();
			System.out.println("New seller registered: " + cleanEmail);
			return newSeller;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		} finally {
			em.close();
		}
	}
	
	public List<Sale> getSalesByStatus(int status) {
		System.out.println(">> HibernateDataAccess: getSalesByStatus => status=" + status);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s WHERE s.status = :status", Sale.class);
			query.setParameter("status", status);
			return new ArrayList<Sale>(query.getResultList());
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<Sale>();
		} finally {
			em.close();
		}
	}
}