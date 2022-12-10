(ns aoc.y2022.d07
  (:require
    [clojure.string :as str]
    [clojure.walk :as walk]
    [clojure.zip :as zip]))

(defn dir-zipper [root]
  (zip/zipper #(= :dir (:type %))
              :children
              #(assoc %1 :children %2)
              root))

(defn handle-line [dir line]
  (cond
    (str/starts-with? line "dir")
    (let [[_ dir-name] (str/split line #" ")]
      (zip/append-child dir {:name dir-name :type :dir :children []}))

    (re-find #"^\d" line)
    (let [[_ size file-name] (re-matches #"(\d+) (.+)" line)
          size (Long/parseLong size)]
      (zip/append-child dir {:name file-name :type :file :size size}))

    (= line "$ cd ..")
    (zip/up dir)

    (str/starts-with? line "$ cd ")
    (let [[_ _ dir-name] (str/split line #" ")]
      (loop [dir (zip/down dir)]
        (let [{:keys [name type]} (zip/node dir)]
          (if (and (= type :dir) (= dir-name name))
            dir
            (recur (zip/right dir))))))

    (= line "$ ls")
    dir

    :else
    (throw (ex-info "unrecognized command" {:command line}))))

(defn add-dir-size [x]
  (if (and (map? x) (= :dir (:type x)))
    (let [size (->> x :children (map :size) (reduce +))]
      (assoc x :size size))
    x))

(defn part-1 [input]
  (let [dir (dir-zipper {:name "/" :type :dir :children []})
        dir (zip/root (reduce handle-line dir (drop 2 (str/split-lines input))))
        dir (walk/postwalk add-dir-size dir)]
    (reduce (fn [sum dir]
              (if (zip/end? dir)
                (reduced sum)
                (let [node (zip/node dir)]
                  (if (and (= :dir (:type node))
                           (<= (:size node) 100000))
                    (+ sum (:size node))
                    sum))))
            0
            (iterate zip/next (dir-zipper dir)))))


(defn part-2 [input]
  (let [dir (dir-zipper {:name "/" :type :dir :children []})
        dir (zip/root (reduce handle-line dir (drop 2 (str/split-lines input))))
        root (walk/postwalk add-dir-size dir)
        total-disk-space 70000000
        min-disk-space 30000000
        total-used-space (:size root)
        free-space (- total-disk-space total-used-space)
        dirs (reduce (fn [dirs node]
                       (if (zip/end? node)
                         (reduced dirs)
                         (let [node (zip/node node)]
                           (if (= :dir (:type node))
                             (conj dirs node)
                             dirs))))
                     []
                     (iterate zip/next (dir-zipper root)))
        dirs (map :size (sort-by :size dirs))]
    (->> dirs
         (filter #(< min-disk-space (+ free-space %)))
         first)))
