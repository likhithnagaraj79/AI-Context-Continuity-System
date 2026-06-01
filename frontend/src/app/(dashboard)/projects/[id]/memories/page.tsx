'use client'

import { useState } from 'react'
import { useParams } from 'next/navigation'
import { useMemories, useMemorySearch } from '@/hooks/use-api'
import { Sidebar } from '@/components/nav/sidebar'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Badge } from '@/components/ui/badge'
import { Skeleton } from '@/components/ui/skeleton'
import { formatDate } from '@/lib/utils'
import { Search, CheckCircle2 } from 'lucide-react'
import type { Memory } from '@/types'

const typeColors: Record<string, 'default' | 'destructive' | 'secondary' | 'outline' | 'success' | 'warning'> = {
  ARCHITECTURE_DECISION: 'default',
  BUG: 'destructive',
  CONSTRAINT: 'warning',
  TODO: 'secondary',
  CODE_DISCUSSION: 'outline',
  CONTEXT: 'secondary',
}

const importanceDot = (n: number) =>
  n >= 8 ? 'bg-red-500' : n >= 5 ? 'bg-amber-500' : 'bg-emerald-500'

function MemoryCard({ memory }: { memory: Memory }) {
  return (
    <Card className="hover:shadow-sm transition-shadow">
      <CardHeader className="pb-2">
        <div className="flex items-start justify-between gap-2">
          <div className="flex items-center gap-2 flex-1 min-w-0">
            <div className={`h-2 w-2 rounded-full shrink-0 ${importanceDot(memory.importance)}`} />
            <CardTitle className="text-sm font-medium leading-tight">{memory.title}</CardTitle>
          </div>
          <div className="flex items-center gap-1.5 shrink-0">
            {memory.resolved && <CheckCircle2 className="h-4 w-4 text-emerald-500" />}
            <Badge variant={typeColors[memory.memoryType] ?? 'secondary'} className="text-xs">
              {memory.memoryType.replace(/_/g, ' ')}
            </Badge>
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <p className="text-sm text-muted-foreground leading-relaxed">{memory.content}</p>
        <p className="text-xs text-muted-foreground mt-2">{formatDate(memory.createdAt)} · importance {memory.importance}/10</p>
      </CardContent>
    </Card>
  )
}

export default function MemoriesPage() {
  const { id } = useParams<{ id: string }>()
  const [query, setQuery] = useState('')
  const { data: allMemories, isLoading } = useMemories(id)
  const { data: searchResults, isFetching: searching } = useMemorySearch(id, query)

  const displayed = query.length > 2 ? searchResults : allMemories

  return (
    <div className="flex min-h-screen">
      <Sidebar projectId={id} />
      <main className="flex-1 p-8">
        <div className="max-w-4xl mx-auto">
          <div className="mb-6">
            <h1 className="text-3xl font-bold tracking-tight">Memories</h1>
            <p className="text-muted-foreground mt-1">Semantic knowledge extracted from your AI conversations</p>
          </div>

          <div className="relative mb-6">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
            <Input className="pl-9" placeholder="Search memories semantically…"
              value={query} onChange={e => setQuery(e.target.value)} />
          </div>

          {isLoading || searching ? (
            <div className="space-y-3">{[1,2,3,4,5].map(i => <Skeleton key={i} className="h-28 rounded-xl" />)}</div>
          ) : displayed?.length === 0 ? (
            <div className="text-center py-16">
              <p className="text-muted-foreground">{query.length > 2 ? 'No memories match your search.' : 'No memories yet. Memories are extracted automatically as AI conversations are captured.'}</p>
            </div>
          ) : (
            <div className="space-y-3">
              {displayed?.map(m => <MemoryCard key={m.id} memory={m} />)}
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
