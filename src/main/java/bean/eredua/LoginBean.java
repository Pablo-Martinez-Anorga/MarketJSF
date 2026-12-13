package bean.eredua;

import java.io.Serializable;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String email;
	private String password;
	private Seller loggedSeller;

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

	public Seller getLoggedSeller() {
		return loggedSeller;
	}

	public void setLoggedSeller(Seller loggedSeller) {
		this.loggedSeller = loggedSeller;
	}

	public boolean isLoggedIn() {
		return loggedSeller != null;
	}

	public String login() {
		BLFacade facade = FacadeBean.getBusinessLogic();
		Seller seller = facade.login(email, password);

		if (seller != null) {
			this.loggedSeller = seller;
			this.password = null;
			return "hasiera";
		} else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Emaila edo pasahitza okerra da.", null));
			return null;
		}
	}

	public String logout() {
		this.loggedSeller = null;
		this.email = null;
		this.password = null;
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "hasiera";
	}
}