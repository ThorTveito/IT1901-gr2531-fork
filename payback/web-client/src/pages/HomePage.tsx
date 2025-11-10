import '../styles/home.css';
import paybackLogo from '../assets/logo.png';
import MainCard from '../components/MainCard';
import InfoCard from '../components/InfoCard';

export default function HomePage() {
  return (
    <div className="main-wrapper">
      <img src={paybackLogo} alt="Payback Logo" />
      <h1>Hi, Welcome back</h1>
      <div className="card-wrapper">
        <MainCard
          title="New Pool"
          subTitle="Create new pool with participants"
          route="/new-pool"
        />
        <MainCard
          title="Active pools"
          subTitle="List over all current active pools"
          route="/active-pools"
        />
        <MainCard
          title="Pool History"
          subTitle="Closed pools with transaction overview"
          route="pool-history"
        />
      </div>
      <InfoCard />
    </div>
  );
}
