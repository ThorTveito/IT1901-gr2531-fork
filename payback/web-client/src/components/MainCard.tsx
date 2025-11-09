import { useNavigate } from 'react-router-dom';
import '../styles/maincard.css';

interface MainCardProps{
    title: string;
    subTitle: string;
    route: string;
}
export default function MainCard({ title, subTitle, route } : MainCardProps) {
  const navigate = useNavigate();

  const handleClick = () => {
    if (route) {
      navigate(route);
    }
  };

  return (
    <div
      className="box"
      onClick={handleClick}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          handleClick();
        }
      }}
      role="button"
      tabIndex={0}
    >
      <h2 className="box-title">{title}</h2>
      <p className="box-subtitle">{subTitle}</p>
    </div>
  );
}
