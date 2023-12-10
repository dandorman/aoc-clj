(ns aoc.y2022.d20
  (:require
    [clojure.edn :as edn]
    [clojure.set :as set]))

(defn parse-input [input]
  (let [v (edn/read-string (str \[ input \]))
        m (reduce (fn [m [prev curr next]]
                    (assoc m curr {:prev prev :next next}))
                  {}
                  (take (count v) (partition 3 1 (cycle v))))]
    [v m]))

(defn render [linked-list]
  (loop [s ""
         linked-list linked-list
         node (key (first linked-list))]
    (if-let [next (get-in linked-list [node :next])]
      (recur (str s node \space)
             (dissoc linked-list node)
             next)
      (println s)))
  linked-list)


(defn mix [numbers linked-list]
  (reduce (fn [m n]
            (->> m
                 (iterate (fn [m]
                            (if (pos? n)
                              (let [{old-prev :prev old-next :next} (get m n)
                                    {new-next :next} (get m old-next)]
                                (-> m
                                    (assoc-in [old-prev :next] old-next)
                                    (assoc-in [old-next :prev] old-prev)
                                    (assoc-in [old-next :next] n)
                                    (assoc-in [n :next] new-next)
                                    (assoc-in [n :prev] old-next)
                                    (assoc-in [new-next :prev] n)))
                              (let [{old-prev :prev old-next :next} (get m n)
                                    {new-prev :prev} (get m old-prev)]
                                (-> m
                                    (assoc-in [old-next :prev] old-prev)
                                    (assoc-in [old-prev :next] old-next)
                                    (assoc-in [old-prev :prev] n)
                                    (assoc-in [n :prev] new-prev)
                                    (assoc-in [n :next] old-prev)
                                    (assoc-in [new-prev :next] n))))))
                 (drop (abs n))
                 first))
          linked-list
          numbers))

(defn part-1 [input]
  (let [[numbers linked-list] (parse-input input)
        mixed (mix numbers linked-list)]
    (->> 0
         (iterate #(get-in mixed [% :next]))
         (take-nth 1000)
         (take 4)
         #_(reduce +))))


(defn part-2 [input])

(comment
  (let [[v _] (parse-input "1\n2\n-3\n3\n-2\n0\n4\n")
        nums v])
  (render (apply mix (parse-input "9 1 2 3")))
  (require '[hashp.core])
  (require '[aoc.util :as u])
  (parse-input (u/input 2022 20 "example"))
  (part-1 [])
  (let [v [1 2 -3 3 -2 0 4]]
    (take (count v) (partition 3 1 (cycle v))))
  ; 1662 is too low
  (part-1 (u/input 2022 20 #_"example")))
