import { useParams } from 'react-router-dom'

export default function BookDetailPage() {
  const { id } = useParams()

  return (
    <div>
      <h1>도서 상세</h1>
      <p>도서 ID: {id}</p>
    </div>
  )
}
