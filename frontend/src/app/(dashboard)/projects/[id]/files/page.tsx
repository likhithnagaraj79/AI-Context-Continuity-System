'use client'

import { useRef, useState } from 'react'
import { useParams } from 'next/navigation'
import { useQuery } from '@tanstack/react-query'
import { api } from '@/lib/api'
import { Sidebar } from '@/components/nav/sidebar'
import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { Badge } from '@/components/ui/badge'
import { formatDate } from '@/lib/utils'
import { Upload, FileText, Image, FileArchive, ExternalLink } from 'lucide-react'
import { useToast } from '@/components/ui/use-toast'
import type { ApiResponse } from '@/types'

interface FileRecord {
  id: string
  originalName: string
  contentType: string | null
  sizeBytes: number | null
  createdAt: string
}

function fileIcon(contentType: string | null) {
  if (!contentType) return FileText
  if (contentType.startsWith('image/')) return Image
  if (contentType === 'application/pdf') return FileText
  return FileArchive
}

function formatBytes(bytes: number | null) {
  if (!bytes) return '—'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

export default function FilesPage() {
  const { id } = useParams<{ id: string }>()
  const inputRef = useRef<HTMLInputElement>(null)
  const [uploading, setUploading] = useState(false)
  const { toast } = useToast()

  const { data: files, isLoading, refetch } = useQuery({
    queryKey: ['files', id],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<FileRecord[]>>(`/api/projects/${id}/files`)
      return data.data
    },
  })

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return
    setUploading(true)
    try {
      const form = new FormData()
      form.append('file', file)
      await api.post(`/api/projects/${id}/files`, form, { headers: { 'Content-Type': 'multipart/form-data' } })
      toast({ title: 'File uploaded' })
      refetch()
    } catch {
      toast({ variant: 'destructive', title: 'Upload failed' })
    } finally {
      setUploading(false)
      if (inputRef.current) inputRef.current.value = ''
    }
  }

  const handleGetUrl = async (fileId: string) => {
    try {
      const { data } = await api.get<ApiResponse<string>>(`/api/projects/${id}/files/${fileId}/url`)
      window.open(data.data, '_blank')
    } catch {
      toast({ variant: 'destructive', title: 'Failed to get file URL' })
    }
  }

  return (
    <div className="flex min-h-screen">
      <Sidebar projectId={id} />
      <main className="flex-1 p-8">
        <div className="max-w-4xl mx-auto">
          <div className="flex items-center justify-between mb-6">
            <div>
              <h1 className="text-3xl font-bold tracking-tight">Files</h1>
              <p className="text-muted-foreground mt-1">Screenshots, PDFs, and uploads from your AI conversations</p>
            </div>
            <div>
              <input ref={inputRef} type="file" className="hidden" onChange={handleUpload} />
              <Button onClick={() => inputRef.current?.click()} disabled={uploading}>
                <Upload className="h-4 w-4 mr-2" />
                {uploading ? 'Uploading…' : 'Upload File'}
              </Button>
            </div>
          </div>

          {isLoading ? (
            <div className="space-y-2">{[1,2,3].map(i => <Skeleton key={i} className="h-16 rounded-lg" />)}</div>
          ) : files?.length === 0 ? (
            <div className="text-center py-16">
              <FileText className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
              <p className="text-muted-foreground">No files yet. Upload files or they'll appear when captured by the extension.</p>
            </div>
          ) : (
            <div className="space-y-2">
              {files?.map(file => {
                const Icon = fileIcon(file.contentType)
                return (
                  <Card key={file.id} className="hover:bg-accent/30 transition-colors">
                    <CardContent className="py-3 flex items-center justify-between gap-4">
                      <div className="flex items-center gap-3 min-w-0">
                        <Icon className="h-5 w-5 text-muted-foreground shrink-0" />
                        <div className="min-w-0">
                          <p className="text-sm font-medium truncate">{file.originalName}</p>
                          <p className="text-xs text-muted-foreground">
                            {formatBytes(file.sizeBytes)} · {formatDate(file.createdAt)}
                          </p>
                        </div>
                      </div>
                      <div className="flex items-center gap-2 shrink-0">
                        {file.contentType && (
                          <Badge variant="outline" className="text-xs hidden sm:inline-flex">{file.contentType.split('/')[1]}</Badge>
                        )}
                        <Button variant="ghost" size="icon" className="h-8 w-8" onClick={() => handleGetUrl(file.id)}>
                          <ExternalLink className="h-4 w-4" />
                        </Button>
                      </div>
                    </CardContent>
                  </Card>
                )
              })}
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
