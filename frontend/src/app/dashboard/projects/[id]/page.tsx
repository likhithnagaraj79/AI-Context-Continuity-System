'use client'

import { useParams } from 'next/navigation'
import Link from 'next/link'
import { useProject, useConversations } from '@/hooks/use-api'
import { Sidebar } from '@/components/nav/sidebar'
import { Card, CardContent } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { formatDate } from '@/lib/utils'
import { MessageSquare, Brain, Cpu, ArrowRight } from 'lucide-react'

export default function ProjectPage() {
  const { id } = useParams<{ id: string }>()
  const { data: project, isLoading } = useProject(id)
  const { data: conversations, isLoading: loadingConvs } = useConversations(id)

  if (isLoading) return (
    <div className="flex min-h-screen">
      <Sidebar projectId={id} />
      <main className="flex-1 p-8"><Skeleton className="h-10 w-64 mb-6" /></main>
    </div>
  )

  return (
    <div className="flex min-h-screen">
      <Sidebar projectId={id} />
      <main className="flex-1 p-8">
        <div className="max-w-5xl mx-auto">
          <div className="mb-8">
            <div className="flex items-center gap-3 mb-1">
              <h1 className="text-3xl font-bold">{project?.name}</h1>
              {project?.platform && <Badge variant="secondary">{project.platform}</Badge>}
            </div>
            {project?.description && <p className="text-muted-foreground">{project.description}</p>}
          </div>

          <div className="grid gap-4 sm:grid-cols-3 mb-8">
            {[
              { href: `/dashboard/projects/${id}`, label: 'Conversations', icon: MessageSquare, count: conversations?.length },
              { href: `/dashboard/projects/${id}/memories`, label: 'Memories', icon: Brain, desc: 'Semantic knowledge' },
              { href: `/dashboard/projects/${id}/context`, label: 'Reconstruct Context', icon: Cpu, desc: 'Resume AI workflow' },
            ].map(item => (
              <Link key={item.href} href={item.href}>
                <Card className="hover:shadow-md transition-shadow cursor-pointer h-full">
                  <CardContent className="pt-6 pb-5">
                    <item.icon className="h-8 w-8 text-primary mb-3" />
                    <p className="font-semibold">{item.label}</p>
                    <p className="text-sm text-muted-foreground mt-0.5">
                      {item.count !== undefined ? `${item.count} captured` : item.desc}
                    </p>
                  </CardContent>
                </Card>
              </Link>
            ))}
          </div>

          <div>
            <h2 className="text-lg font-semibold mb-4">Recent Conversations</h2>
            {loadingConvs ? (
              <div className="space-y-2">{[1,2,3].map(i => <Skeleton key={i} className="h-16 rounded-lg" />)}</div>
            ) : conversations?.length === 0 ? (
              <p className="text-muted-foreground text-sm">No conversations yet. Install the browser extension to start capturing.</p>
            ) : (
              <div className="space-y-2">
                {conversations?.slice(0, 10).map(conv => (
                  <Link key={conv.id} href={`/dashboard/projects/${id}/conversations/${conv.id}`}>
                    <Card className="hover:bg-accent/50 transition-colors cursor-pointer">
                      <CardContent className="py-4 flex items-center justify-between">
                        <div>
                          <p className="font-medium text-sm">{conv.title ?? 'Untitled conversation'}</p>
                          <p className="text-xs text-muted-foreground mt-0.5">{conv.platform} · {formatDate(conv.startedAt)}</p>
                        </div>
                        <ArrowRight className="h-4 w-4 text-muted-foreground shrink-0" />
                      </CardContent>
                    </Card>
                  </Link>
                ))}
              </div>
            )}
          </div>
        </div>
      </main>
    </div>
  )
}
