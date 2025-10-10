import { useNavigate } from "react-router-dom"

export default function ActivePoolPage(){
    const navigate = useNavigate()

    return(
        <div>
            <button onClick={() => navigate(-1)}> Back</button>
            <p>Active Pool Page</p>
        </div>
    )
}