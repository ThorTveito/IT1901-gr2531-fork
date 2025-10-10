import { useNavigate } from "react-router-dom"

export default function PoolHistoryPage(){
    const navigate = useNavigate()

    return(
        <div>
            <button onClick={() => navigate(-1)}> Back</button>
            <p>Pool History Page</p>
        </div>
    )
}