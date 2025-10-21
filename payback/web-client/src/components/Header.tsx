import { useNavigate } from "react-router-dom";
import paybackLogo from "../assets/logo.png";

export default function Header() {
  const navigate = useNavigate();
  return (
    <header>
      <img
        src={paybackLogo}
        width={300}
        onClick={() => navigate("/")}
        style={{ cursor: "pointer" }}
        alt="payback logo"
      />
    </header>
  );
}
