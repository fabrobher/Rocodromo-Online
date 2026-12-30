import FormGenerator from "../../components/formGenerator/formGenerator";
import tokenService from "../../services/token.service";
import "../../static/css/auth/authButton.css";
import "../../static/css/auth/authPage.css";
import { registerFormUserInputs } from "./form/registerFormUserInputs";

export default function Register() {
  async function handleSubmit({ values }) {
    try {
      const response = await fetch("/api/v1/auth/signup", {
        headers: { "Content-Type": "application/json" },
        method: "POST",
        body: JSON.stringify(values),
      });

      if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        alert(error.message || "Registration failed.");
        return;
      }

      const { username, password } = values;
      const loginResponse = await fetch("/api/v1/auth/signin", {
        headers: { "Content-Type": "application/json" },
        method: "POST",
        body: JSON.stringify({ username, password }),
      });

      if (!loginResponse.ok) {
        alert("Your account was created. Please sign in.");
        window.location.href = "/login";
        return;
      }

      const data = await loginResponse.json();
      tokenService.setUser(data);
      tokenService.updateLocalAccessToken(data.token);
      window.location.href = "/profile";
    } catch {
      alert("Unable to reach the server. Please try again.");
    }
  }

  return (
    <div className="auth-page-container">
      <h1>Register</h1>
      <div className="auth-form-container">
        <FormGenerator
          inputs={registerFormUserInputs}
          onSubmit={handleSubmit}
          numberOfColumns={1}
          listenEnterKey
          buttonText="Save"
          buttonClassName="auth-button"
        />
      </div>
    </div>
  );
}
