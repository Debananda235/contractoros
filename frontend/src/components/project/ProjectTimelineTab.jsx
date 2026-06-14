import { useQuery } from '@tanstack/react-query';
import {
  Box, List, ListItem, ListItemText, Skeleton, Typography,
} from '@mui/material';
import { timelineApi } from '../../api';

export default function ProjectTimelineTab({ projectId }) {
  const { data: events, isLoading } = useQuery({
    queryKey: ['timeline', projectId],
    queryFn: () => timelineApi.project(projectId).then((r) => r.data.data),
  });

  if (isLoading) return <Skeleton variant="rounded" height={200} />;

  if (!events?.length) {
    return (
      <Typography color="text.secondary" align="center" py={4}>
        No activity recorded yet. Events appear when you add expenses, materials, progress, and documents.
      </Typography>
    );
  }

  return (
    <List>
      {events.map((e) => (
        <ListItem key={e.id} alignItems="flex-start" sx={{ px: 0 }}>
          <ListItemText
            primary={
              <Box display="flex" justifyContent="space-between" gap={2}>
                <Typography fontWeight={600}>{e.title}</Typography>
                <Typography variant="caption" color="text.secondary" whiteSpace="nowrap">
                  {e.createdAt ? new Date(e.createdAt).toLocaleString() : ''}
                </Typography>
              </Box>
            }
            secondary={
              <>
                <Typography variant="body2" color="text.secondary">{e.eventType?.replace(/_/g, ' ')}</Typography>
                {e.description && (
                  <Typography variant="body2" mt={0.5}>{e.description}</Typography>
                )}
              </>
            }
          />
        </ListItem>
      ))}
    </List>
  );
}
