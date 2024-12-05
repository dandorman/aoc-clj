(ns aoc.y2024.d05
  (:require
    [aoc.util :as u]
    [clojure.edn :as edn]
    [clojure.set :as set]
    [clojure.string :as str]))

(defn parse-rules [rules]
  (reduce (fn [page->dependencies rule]
            (let [[dependency page] (->> (str/split rule #"\|")
                                         (map ^[String] Long/parseLong))]
              (update page->dependencies page (fnil conj #{}) dependency)))
          {}
          rules))

(defn parse-updates [updates]
  (mapv #(edn/read-string (str \[ % \])) updates))

(defn parse-input [input]
  (let [[rules updates] (u/contiguous-lines input)]
    [(parse-rules rules)
     (parse-updates updates)]))

(defn satisfies-rules? [rules pages idx]
  (let [following-pages (into #{} (subvec pages (inc idx)))
        page (nth pages idx)
        page-rules (get rules page #{})]
    (empty? (set/intersection following-pages page-rules))))

(defn valid-update? [rules pages]
  (every? (partial satisfies-rules? rules pages)
          (range 0 (count pages))))

(defn part-1 [input]
  (let [[rules updates] (parse-input input)
        valid-updates (filter (partial valid-update? rules) updates)]
    (transduce
      (map (fn [pages] (nth pages (/ (count pages) 2))))
      +
      valid-updates)))

(defn insert [tree rules page]
  (if (:value tree)
    (if ((or (rules page) #{}) (:value tree))
      (update tree :right insert rules page)
      (if ((rules (:value tree)) page)
        (if (:left tree)
          {:value page :left (:left tree) :right (dissoc tree :left)}
          {:value page :right tree})
        (update tree :left insert rules page)))
    (assoc tree :value page)))

(defn sort-tree [{:keys [value left right]}]
  (concat (when left (sort-tree left)) [value] (when right (sort-tree right))))

(defn page-sort [rules pages]
  (loop [tree nil
         [page & pages] pages]
    (if (nil? page)
      (sort-tree tree)
      (recur
        (insert tree rules page)
        pages))))

(defn part-2 [input]
  (let [[rules updates] (parse-input input)
        invalid-updates (remove (partial valid-update? rules) updates)]
    (transduce
      (comp
        (map (partial page-sort rules))
        (map (fn [pages] (nth pages (/ (count pages) 2)))))
      +
      invalid-updates)))
