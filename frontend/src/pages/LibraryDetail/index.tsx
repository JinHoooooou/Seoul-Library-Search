import { useParams } from 'react-router-dom'

export default function LibraryDetailPage() {
  const { id } = useParams()

  return (
    <div>
      <h1>도서관 상세</h1>
      <p>도서관 ID: {id}</p>
    </div>
  )
}
