import { useRemote } from '../data/useRemote';
import RemoteStatus from '../components/RemoteStatus';
import React from 'react';
import MainLayout from '../layouts/MainLayout';
import BlogCard from '../components/BlogCard';
import { getStoredBlogs } from '../data/data';

const BlogPage = () => {
  const blogsState = useRemote(getStoredBlogs);
  const blogs = blogsState.data;

  return (
    <MainLayout><RemoteStatus states={[blogsState]} />
      <h2 className="fw-bold mb-4">📖 Blog y Consejos de Perfumería</h2>
      <div className="row row-cols-1 row-cols-md-2 g-4">
        {blogs.map(blog => (
          <div className="col" key={blog.id}>
            <BlogCard blog={blog} />
          </div>
        ))}
      </div>
    </MainLayout>
  );
};

export default BlogPage;