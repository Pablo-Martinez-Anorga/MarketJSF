package bean.eredua;

import businessLogic.BLFacade;
import businessLogic.BLFacadeImplementation;
import dataAccess.HibernateDataAccess;

public class FacadeBean {
	private static FacadeBean singleton = new FacadeBean();
	private static BLFacade facadeInterface;

	private FacadeBean() {
		try {
			facadeInterface = new BLFacadeImplementation(new HibernateDataAccess());
		} catch (Exception e) {
			System.out.println("FacadeBean: error al crear la lógica de negocio: " + e.getMessage());
			e.printStackTrace();
		}
	}

	public static BLFacade getBusinessLogic() {
		return facadeInterface;
	}
}