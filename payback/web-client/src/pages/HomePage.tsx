import "../styles/home.css"
import paybackLogo from "../assets/logo.png"

export default function HomePage(){
    return(
        <div className="main-wrapper">
            <img src={paybackLogo} alt="Payback Logo" />
            <h1>Hi, Welcome back</h1>
        </div>
    )
}