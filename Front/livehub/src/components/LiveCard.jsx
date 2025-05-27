import { Link } from 'react-router-dom'
import './LiveCard.css'

function LiveCard({ stream }) {
  return (
    <div className="live-card">
      <Link to={`/live/${stream.id}`} className="live-card-link">
        <div className="thumbnail-container">
          <img src={stream.thumbnail || "/placeholder.svg"} alt={stream.title} className="thumbnail" />
          <div className="live-badge">LIVE</div>
          <div className="viewers-count">
            <i className="fas fa-eye"></i> {stream.viewers.toLocaleString()}
          </div>
        </div>
        <div className="streamer-info">
          <div className="streamer-avatar">
            <img src={stream.streamerAvatar || "/placeholder.svg"} alt={stream.streamerName} />
          </div>
          <div className="stream-details">
            <h3 className="stream-title">{stream.title}</h3>
            <p className="streamer-name">{stream.streamerName}</p>
            <p className="stream-category">{stream.category}</p>
          </div>
        </div>
      </Link>
    </div>
  )
}

export default LiveCard