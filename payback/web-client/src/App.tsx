import './App.css';
import { Route, Routes, BrowserRouter } from 'react-router-dom';
import HomePage from './pages/HomePage';
import ActivePoolPage from './pages/ActivePoolsPage';
import NewPoolPage from './pages/NewPoolPage';
import PoolHistoryPage from './pages/PoolHistoryPage';
import PoolDetailsPage from './pages/PoolDetailsPage';

function App() {
  return (
    <div className="App">
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/new-pool" element={<NewPoolPage />} />
          <Route path="/active-pools" element={<ActivePoolPage />} />
          <Route path="/pool-history" element={<PoolHistoryPage />} />
          <Route path="/pools/:poolId" element={<PoolDetailsPage />} />
        </Routes>
      </BrowserRouter>
    </div>
  );
}

export default App;
