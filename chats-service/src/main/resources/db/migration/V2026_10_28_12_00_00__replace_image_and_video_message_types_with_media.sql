update chats.message
set type = 'MEDIA'
where type in ('IMAGE', 'VIDEO');
