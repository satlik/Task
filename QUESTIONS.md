# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
I would standardize the flow so that API resources call application use cases, use cases depend on domain-facing repository interfaces, and persistence adapters implement those interfaces. The domain and use-case layers should not depend directly on Panache, Hibernate, or database entity classes.
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
Both approach have advantages and disadvantages. While using OpenAPI, the generated code adds complexity to the build process, but also provides a clear contract befor the implementation.
Coding endpoints directly is simpler for small APIs. It gives developers full control over resource classes and domain mapping, but documentation is a overhead.
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
My first priority would be unit test coverage for use cases.