import { useNavigate } from "react-router-dom";
import "../styles/backbutton.css";
import { ArrowBigLeft } from "lucide-react";

export default function BackButton() {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate(-1);
  };
  return (
      <button className="back-btn" onClick={handleClick}>
        <ArrowBigLeft /> Back
      </button>
  );
}
