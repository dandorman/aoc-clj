(ns aoc.y2024.d23
  (:require
    [clojure.set :as set]
    [clojure.string :as str]))

(defn add-connections [connections line]
  (let [a (subs line 0 2)
        b (subs line 3)]
    (-> connections
        (update a (fnil conj #{}) b)
        (update b (fnil conj #{}) a))))

(defn parse-input [input]
  (->> input
       str/split-lines
       (reduce add-connections {})))

(defn next-node [connections path]
  (let [node (peek path)
        nodes (get connections node)]
    (map #(conj path %) nodes)))

(defn traverse-edges [connections n paths]
  (if (zero? n)
    paths
    (let [paths (mapcat #(next-node connections %) paths)]
      (recur connections (dec n) paths))))

(defn part-1 [input]
  (let [connections (parse-input input)]
    (->> connections
         keys
         (into #{}
           (comp
             (mapcat #(traverse-edges connections 3 [[%]]))
             (filter #(= (first %) (peek %)))
             (filter #(= 3 (count (set %))))
             (filter (fn [path] (some #(str/starts-with? % "t") path)))
             (map set)))
         count)))

(defn next-nodes [connections group]
  (mapcat (fn [node]
            (->> node
                 (get connections)
                 (into #{}
                       (comp
                         (remove group)
                         (map #(conj group %))))
                 (filter (fn [group]
                           (every? #(set/superset? (conj (get connections %) %)
                                                   group)
                                   group)))))
          group))

(defn largest-group [connections]
  (loop [groups (->> connections
                     keys
                     (map hash-set)
                     (into #{}))
         size 2]
    (let [groups' (->> (mapcat #(next-nodes connections %) groups)
                       (filter #(= (count %) size))
                       (into #{}))]
      (if (empty? groups')
        (first groups)
        (recur groups' (inc size))))))

(defn part-2 [input]
  (let [connections (parse-input input)]
    (->> connections
         largest-group
         sort
         (str/join ","))))
