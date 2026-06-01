'use client'

import Link from 'next/link'
import { useProjects, useDeleteProject } from '@/hooks/use-api'
import { Sidebar } from '@/components/nav/sidebar'
import { CreateProjectDialog } from '@/components/features/projects/create-project-dialog'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { formatDate } from '@/lib/utils'
import { Trash2, ArrowRight } from 'lucide-react'
import { useToast } from '@/components/ui/use-toast'

export default function DashboardPage() {
  const { data: projects, isLoading } = useProjects()
  const { mutateAsync: deleteProject } = useDeleteProject()
  const { toast } = useToast()

  const handleDelete = async (id: string, name: string) => {
    if (!confirm(`Delete project "${name}"? This cannot be undone.`)) return
    try {
      await deleteProject(id)
      toast({ title: 'Project deleted' })
    } catch {
      toast({ variant: 'destructive', title: 'Failed to delete project' })
    }
  }

  return (
    <div className="flex min-h-screen">
      <Sidebar />
      <main className="flex-1 p-8">
        <div className="max-w-5xl mx-auto">
          <div className="flex items-center justify-between mb-8">
            <div>
              <h1 className="text-3xl font-bold tracking-tight">Projects</h1>
              <p className="text-muted-foreground mt-1">Manage your AI conversation projects</p>
            </div>
            <CreateProjectDialog />
          </div>

          {isLoading ? (
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {[1, 2, 3].map(i => <Skeleton key={i} className="h-40 rounded-xl" />)}
            </div>
          ) : projects?.length === 0 ? (
            <div className="text-center py-24">
              <p className="text-muted-foreground text-lg">No projects yet.</p>
              <p className="text-muted-foreground text-sm mt-1">Create one to start capturing AI conversations.</p>
            </div>
          ) : (
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {projects?.map(project => (
                <Card key={project.id} className="group hover:shadow-md transition-shadow">
                  <CardHeader className="pb-2">
                    <div className="flex items-start justify-between">
                      <div className="flex-1 min-w-0">
                        <CardTitle className="text-base truncate">{project.name}</CardTitle>
                        {project.platform && (
                          <Badge variant="secondary" className="mt-1 text-xs">{project.platform}</Badge>
                        )}
                      </div>
                      <Button variant="ghost" size="icon" className="opacity-0 group-hover:opacity-100 h-7 w-7 shrink-0"
                        onClick={() => handleDelete(project.id, project.name)}>
                        <Trash2 className="h-3.5 w-3.5 text-muted-foreground" />
                      </Button>
                    </div>
                    {project.description && (
                      <CardDescription className="text-xs line-clamp-2 mt-1">{project.description}</CardDescription>
                    )}
                  </CardHeader>
                  <CardContent>
                    <div className="flex items-center justify-between">
                      <p className="text-xs text-muted-foreground">{formatDate(project.updatedAt)}</p>
                      <Link href={`/dashboard/projects/${project.id}`}>
                        <Button variant="ghost" size="sm" className="h-7 text-xs">
                          Open <ArrowRight className="h-3 w-3 ml-1" />
                        </Button>
                      </Link>
                    </div>
                  </CardContent>
                </Card>
              ))}
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
