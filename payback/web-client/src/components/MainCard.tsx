import "../styles/maincard.css"

interface MainCardProps{
    title?: string;
    subTitle?: string;
}
export default function MainCard({title, subTitle} : MainCardProps){
    return(
        <div className="box">
            <h2 className="box-title">{title}</h2>
            <p className="box-subtitle">{subTitle}</p>
        </div>
    )
}