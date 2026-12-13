package bean.eredua;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("registerBean")
@RequestScoped
public class RegisterBean {

	@Inject
	private LoginBean loginBean;

	private String name;
	private String email;
	private String password;
	private String confirmPassword;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}

	public String register() {
		if (email == null || !email.trim().contains("@") || !email.trim().contains(".")) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Email formatu baliogabea.", null));
			return null;
		}

		if (password == null || !password.equals(confirmPassword)) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Pasahitzak ez datoz bat.", null));
			return null;
		}

		BLFacade facade = FacadeBean.getBusinessLogic();
		Seller newSeller = facade.register(email, name, password);

		if (newSeller != null) {
			loginBean.setLoggedSeller(newSeller);
			return "hasiera";
		} else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Email hori jada erregistratuta dago.", null));
			return null;
		}
	}
}