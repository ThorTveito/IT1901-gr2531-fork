import { useNavigate } from "react-router-dom"

export default function NewPoolPage(){
    const navigate = useNavigate()

    return(
        <div>
            <button onClick={() => navigate(-1)}> Back</button>
            <p>New Pool page</p>
        </div>
    )
}