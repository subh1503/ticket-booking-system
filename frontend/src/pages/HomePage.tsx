import { useAuth } from '../auth/AuthContext'

// Placeholder data until catalog-service has real endpoints
const movies = [
  { id: 1, title: 'Sample Movie A', genre: 'Action', duration: '2h 10m' },
  { id: 2, title: 'Sample Movie B', genre: 'Comedy', duration: '1h 45m' },
  { id: 3, title: 'Sample Movie C', genre: 'Drama', duration: '2h 25m' },
  { id: 4, title: 'Sample Movie D', genre: 'Thriller', duration: '1h 58m' },
]

export default function HomePage() {
  const { user } = useAuth()

  return (
    <section>
      <h1>Now showing</h1>
      <p className="muted">
        {user ? 'Pick a movie to see its shows.' : 'Log in to book seats.'}
      </p>

      <div className="movie-grid">
        {movies.map(movie => (
          <article key={movie.id} className="movie-card">
            <div className="poster">{movie.title.slice(-1)}</div>
            <h3>{movie.title}</h3>
            <p className="muted">{movie.genre} · {movie.duration}</p>
            <button disabled={!user}>Book seats</button>
          </article>
        ))}
      </div>
    </section>
  )
}