(ns aoc.y2023.d14
  (:require
    [aoc.util :as u]
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv vec)))

(defn roll* [row]
  (let [chunks (partition-by #{\#} row)]
    (->> chunks
         (mapcat (fn [chunk]
                   (let [freqs (frequencies chunk)]
                     (concat (repeat (freqs \O 0) \O)
                             (repeat (freqs \. 0) \.)
                             (repeat (freqs \# 0) \#)))))
         vec)))

(defmulti roll (fn [dir _] dir))

(defmethod roll :north
  [_ platform]
  (->> platform
       u/transpose
       (mapv roll*)
       u/transpose))

(defmethod roll :south
  [_ platform]
  (->> platform
       u/transpose
       (into [] (comp (map reverse) (map roll*) (map reverse) (map vec)))
       u/transpose))

(defmethod roll :west
  [_ platform]
  (->> platform
       (mapv roll*)))

(defmethod roll :east
  [_ platform]
  (->> platform
       (into [] (comp (map reverse) (map roll*) (map reverse) (map vec)))))

(defmethod roll :default
  [dir _]
  (assert false (format "unsupported `dir` arg: %s" (str dir))))

(defn load* [platform idx]
  (let [row (nth platform (- (count platform) (inc idx)))]
    (* (inc idx) (get (frequencies row) \O 0))))

(defn load [platform]
  (transduce (map (partial load* platform)) + (range (count platform))))

(defn part-1 [input]
  (->> input
       parse-input
       (roll :north)
       load))

(def spin-cycle (comp (partial roll :east)
                      (partial roll :south)
                      (partial roll :west)
                      (partial roll :north)))

(defn part-2 [input]
  (loop [platform (parse-input input)
         platform->idx {platform 0}
         loads [(load platform)]]
    (let [platform' (spin-cycle platform)]
      (if-let [idx (get platform->idx platform')]
        (let [load-cycle (drop idx loads)
              load-idx (mod (- 1000000000 idx) (count load-cycle))]
          (nth load-cycle load-idx))
        (recur platform'
               (assoc platform->idx platform' (count loads))
               (conj loads (load platform')))))))
